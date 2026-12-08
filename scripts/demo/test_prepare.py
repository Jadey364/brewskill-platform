"""Safety regression tests; no Docker/API calls or database writes."""
import importlib.util
import io
from pathlib import Path
import unittest
from unittest.mock import MagicMock, patch
import urllib.error

spec = importlib.util.spec_from_file_location('prepare', Path(__file__).with_name('prepare.py'))
demo = importlib.util.module_from_spec(spec)
spec.loader.exec_module(demo)


class PreparationSafetyTest(unittest.TestCase):
    def test_apply_without_confirmation_cannot_inspect_or_mutate(self):
        with patch('sys.argv', ['prepare.py', '--apply']), patch.object(demo, 'target') as target:
            with self.assertRaisesRegex(RuntimeError, 'confirmation|confirm'):
                demo.main()
            target.assert_not_called()

    def test_changed_protected_account_prevents_destructive_sql(self):
        with patch.object(demo, 'identity_snapshot', return_value=['changed']), patch.object(demo, 'sql') as sql:
            with self.assertRaisesRegex(RuntimeError, 'Protected'):
                demo.cleanup('2,3,13', ['original'], sorted(demo.TABLES - demo.SYSTEM_TABLES))
            sql.assert_not_called()

    def test_transaction_preserves_system_and_retained_identity_rows(self):
        with patch.object(demo, 'identity_snapshot', return_value=['original']), patch.object(demo, 'sql') as sql:
            demo.cleanup('2,3,13', ['original'], sorted(demo.TABLES - demo.SYSTEM_TABLES))
            statement = sql.call_args.args[0]
            for table in demo.SYSTEM_TABLES:
                self.assertNotIn('DELETE FROM ' + table, statement)
            self.assertIn('DELETE FROM users WHERE id NOT IN (2,3,13)', statement)
            self.assertTrue(statement.startswith('BEGIN;'))
            self.assertTrue(statement.endswith('COMMIT;'))
            self.assertNotIn('TRUNCATE', statement)
            self.assertNotIn('DISABLE', statement)

    def test_unknown_media_path_fails_before_any_process(self):
        with patch.object(demo, 'run') as run:
            with self.assertRaisesRegex(RuntimeError, 'media key'):
                demo.remove_old_media({'avatars': ['../../retained.png']})
            run.assert_not_called()

    def test_cleanup_cannot_accept_immutable_system_table(self):
        with patch.object(demo, 'sql') as sql:
            with self.assertRaises(RuntimeError):
                demo.cleanup('2,3,13', [], ['administrative_audit_log'])
            sql.assert_not_called()

    def test_rate_limit_waits_and_retries_only_a_known_rejection(self):
        api = demo.Api()
        response = MagicMock()
        response.__enter__.return_value.read.return_value = b'{"data":{"id":1}}'
        error = urllib.error.HTTPError(demo.BASE + '/auth/register', 429, 'Rate limited',
                                       {'Retry-After': '2'}, io.BytesIO(b'{}'))
        with patch.object(api.opener, 'open', side_effect=[error, response]) as opening, patch.object(demo.time, 'sleep') as sleep:
            self.assertEqual(api.call('POST', '/auth/register', {'name': 'Example'}, auth=False), {'id': 1})
            sleep.assert_called_once_with(2)
            self.assertEqual(opening.call_args_list[0].args[0].data, opening.call_args_list[1].args[0].data)

    def test_ambiguous_transport_error_does_not_replay_mutation(self):
        api = demo.Api()
        with patch.object(api.opener, 'open', side_effect=urllib.error.URLError('Offline')) as opening, patch.object(demo.time, 'sleep') as sleep:
            with self.assertRaises(urllib.error.URLError):
                api.call('POST', '/practice/evidence', b'body')
            opening.assert_called_once()
            sleep.assert_not_called()

    def test_completed_account_resume_does_not_register_or_approve_again(self):
        account = demo.CONTENT['accounts'][0]
        username, name, role = account
        existing = [{'username': username, 'full_name': name, 'email': username + '@example.com', 'status': 'ACTIVE'}]
        api, admin = MagicMock(), MagicMock()
        api.login.return_value = {'accessToken': 'opaque', 'onboardingStatus': 'COMPLETED',
                                  'user': {'userId': 52, 'assignedRoles': [role]}}
        with patch.object(demo, 'query', return_value=existing), patch.object(demo, 'Api', return_value=api), patch.dict(demo.CONTENT, {'accounts': [account]}):
            _, identities = demo.registration(admin)
        self.assertEqual(identities, {username: 52})
        api.post_auth.assert_not_called()
        admin.call.assert_not_called()


if __name__ == '__main__':
    unittest.main()
