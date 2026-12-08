"""Explicit, development-only canonical BrewSkill demo preparation. No startup hook.

Python standard library only. All new business/auth/media writes go through HTTP
services. SQL is restricted to inspection and the owner's atomic data cleanup.
"""
import argparse
import hashlib
import http.cookiejar
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tarfile
import time
from datetime import datetime, timedelta, timezone
import urllib.error
import urllib.request

ROOT = Path(__file__).resolve().parents[2]
WORK = ROOT / 'work' / 'demo-data'
CONTENT_PATH = Path(__file__).with_name('content.json')
CONTENT = json.loads(CONTENT_PATH.read_text(encoding='utf-8'))
ALL_MEDIA = CONTENT['media'] + CONTENT.get('extraMedia', [])
# Use the canonical IPv4 loopback binding directly; Windows localhost IPv6 fallback
# otherwise adds a connection delay to every request. Public review URL stays localhost.
BASE = 'http://127.0.0.1:8080/api'
CONFIRM = 'REPLACE LOCAL BREWSKILL DEMO DATA'
COMPOSE = ['docker', 'compose', '--project-name', 'brewskill', '--file', str(ROOT / 'docker-compose.yml')]
TABLES = set('administrative_audit_log analytics assessments auth_grants auth_request_limits certificates competency_criteria competency_groups competency_skills criterion_scores flyway_schema_history identity_contexts identity_email_challenges identity_refresh_sessions identity_refresh_tokens identity_reset_grants manager_role_requests practice_evidence role_policy_remediations training_assignment_notices training_materials training_program_enrollments training_program_skills training_programs user_default_roles user_roles users'.split())
SYSTEM_TABLES = {'administrative_audit_log', 'flyway_schema_history', 'auth_request_limits'}
USER_SCOPED = {'users': 'id', 'user_roles': 'user_id', 'user_default_roles': 'user_id',
               'auth_grants': 'user_id', 'identity_contexts': 'user_id',
               'identity_email_challenges': 'user_id', 'identity_refresh_sessions': 'user_id',
               'identity_reset_grants': 'user_id', 'role_policy_remediations': 'user_id'}
PROTECTED_QUERY = "username IN ('thaonhi123','admin123') OR email='23110004@student.hcmute.edu.vn'"
KEY_PATTERNS = {
    'avatars': r'[0-9a-f-]{36}\.png',
    'practice-media': r'[0-9a-f-]{36}\.(jpg|mp4)',
    'training-documents': r'[0-9a-f-]{36}\.pdf',
}


def require(condition, message):
    if not condition:
        raise RuntimeError(message)


def run(command, *, data=None, output=None):
    result = subprocess.run(command, input=data, stdout=output or subprocess.PIPE,
                            stderr=subprocess.PIPE, cwd=ROOT)
    if result.returncode:
        # Commands never contain credentials. Keep database errors out of public logs.
        raise RuntimeError(f'Command failed ({result.returncode}): {command[:4]}')
    return result.stdout or b''


def compose(*args, **kwargs):
    return run(COMPOSE + list(args), **kwargs)


def sql(statement):
    return compose('exec', '-T', 'postgres', 'sh', '-c',
                   'psql -X -qAt -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"',
                   data=statement.encode('utf-8')).decode('utf-8').strip()


def query(statement):
    text = sql('BEGIN READ ONLY; SELECT coalesce(json_agg(t),\'[]\'::json) FROM (' + statement + ') t; COMMIT;')
    return json.loads(text)


def literal(value):
    return "'" + str(value).replace("'", "''") + "'"


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def save(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2, ensure_ascii=False) + '\n', encoding='utf-8')


def inspect(name):
    return json.loads(run(['docker', 'inspect', name]))[0]


def target():
    require(run(['git', 'branch', '--show-current']).decode().strip() == 'chore/demo-data',
            'Use chore/demo-data. No branch or working changes were altered.')
    backend = inspect('brewskill-backend-1')
    postgres = inspect('brewskill-postgres-1')
    gateway = inspect('brewskill-gateway-1')
    for container in (backend, postgres, gateway):
        require(container['Config']['Labels'].get('com.docker.compose.project') == 'brewskill',
                'Unexpected Compose project.')
    env = dict(row.split('=', 1) for row in backend['Config']['Env'])
    require(all(env.get(k) == v for k, v in {'DB_HOST': 'postgres', 'DB_PORT': '5432',
            'DB_NAME': 'brewskill', 'DB_USERNAME': 'brewskill', 'SPRING_PROFILES_ACTIVE': 'dev'}.items()),
            'Only the verified local dev database is supported.')
    require(gateway['HostConfig']['PortBindings'].get('80/tcp') == [{'HostIp': '127.0.0.1', 'HostPort': '8080'}],
            'Canonical gateway must be loopback localhost:8080.')
    require(any(m.get('Name') == 'brewskill_brewskill_postgres_data' for m in postgres['Mounts']),
            'Unexpected PostgreSQL volume.')
    for directory in KEY_PATTERNS:
        require(any(m['Type'] == 'volume' and m['Destination'] == '/var/lib/brewskill/' + directory
                    for m in backend['Mounts']), 'Unexpected media storage mount.')
    require(set(r['tablename'] for r in query("SELECT tablename FROM pg_tables WHERE schemaname='public'")) == TABLES,
            'Schema inventory changed. Review before deleting anything.')
    require(not query("SELECT conname FROM pg_constraint WHERE contype='f' AND "
                      "(conrelid='administrative_audit_log'::regclass OR confrelid='administrative_audit_log'::regclass)"),
            'An audit foreign key now blocks the approved account cleanup. Stop for owner resolution.')
    triggers = query("SELECT tgname FROM pg_trigger WHERE NOT tgisinternal AND tgrelid IN "
                     "(SELECT oid FROM pg_class WHERE relnamespace='public'::regnamespace)")
    require({r['tgname'] for r in triggers} == {'administrative_audit_immutable', 'identity_assigned_roles',
            'identity_default_roles', 'identity_user_state'}, 'Unexpected trigger; review data dependencies.')
    protected = query('SELECT id,username,email FROM users WHERE ' + PROTECTED_QUERY + ' ORDER BY id')
    require(len(protected) == 3 and len({r['id'] for r in protected}) == 3,
            'Exactly three distinct protected accounts must exist.')
    require(sum(r['username'] == 'thaonhi123' for r in protected) == 1 and
            sum(r['username'] == 'admin123' for r in protected) == 1 and
            sum(r['email'] == '23110004@student.hcmute.edu.vn' for r in protected) == 1,
            'Protected identifiers do not match exact database values.')
    require(query("SELECT u.username FROM users u JOIN user_roles r ON r.user_id=u.id WHERE r.role='ADMIN'") ==
            [{'username': 'admin123'}], 'admin123 must be the only administrator.')
    return env, protected


def counts():
    rows = query(' UNION ALL '.join(f'SELECT {literal(table)} AS name,count(*) AS n FROM {table}'
                                   for table in sorted(TABLES)))
    return {row['name']: row['n'] for row in rows}


def identity_snapshot(ids):
    # last_login_at is authentic login telemetry, not profile or credential configuration.
    return query(f"SELECT to_jsonb(u)-'last_login_at' AS account, "
                 f"(SELECT jsonb_agg(r ORDER BY role) FROM user_roles r WHERE user_id=u.id) AS roles, "
                 f"(SELECT jsonb_agg(r ORDER BY role) FROM user_default_roles r WHERE user_id=u.id) AS defaults "
                 f"FROM users u WHERE id IN ({ids}) ORDER BY id")


def immutable_snapshot():
    return {'audit': query('SELECT * FROM administrative_audit_log ORDER BY id'),
            'flyway': query('SELECT * FROM flyway_schema_history ORDER BY installed_rank'),
            'constraints': query("SELECT conname,pg_get_constraintdef(oid) AS definition FROM pg_constraint "
                                 "WHERE connamespace='public'::regnamespace ORDER BY conname,definition"),
            'triggers': query("SELECT tgname,pg_get_triggerdef(oid) AS definition FROM pg_trigger "
                              "WHERE NOT tgisinternal AND tgrelid IN(SELECT oid FROM pg_class "
                              "WHERE relnamespace='public'::regnamespace) ORDER BY tgname")}


def cleanup_order():
    edges = query("SELECT child.relname AS child,parent.relname AS parent FROM pg_constraint c "
                  "JOIN pg_class child ON child.oid=c.conrelid JOIN pg_class parent ON parent.oid=c.confrelid "
                  "WHERE c.contype='f' AND child.relnamespace='public'::regnamespace")
    incoming = {table: 0 for table in TABLES}
    adjacency = {table: set() for table in TABLES}
    for edge in edges:
        a, b = edge['child'], edge['parent']
        require(a in TABLES and b in TABLES, 'Unknown foreign-key dependency.')
        if b not in adjacency[a]:
            adjacency[a].add(b)
            incoming[b] += 1
    order = []
    while len(order) < len(TABLES):
        candidates = sorted(t for t, degree in incoming.items() if degree == 0 and t not in order)
        require(candidates, 'Cyclic dependency requires explicit review.')
        for table in candidates:
            order.append(table)
            for parent in adjacency[table]:
                incoming[parent] -= 1
    return [t for t in order if t not in SYSTEM_TABLES]


def media_to_remove(ids):
    return {
        'avatars': [r['key'] for r in query(f'SELECT DISTINCT avatar_key AS key FROM users WHERE id NOT IN ({ids}) '
                    f'AND avatar_key IS NOT NULL AND avatar_key NOT IN (SELECT avatar_key FROM users '
                    f'WHERE id IN ({ids}) AND avatar_key IS NOT NULL)')],
        'practice-media': [r['key'] for r in query('SELECT DISTINCT media_key AS key FROM practice_evidence WHERE media_key IS NOT NULL')],
        'training-documents': [r['key'] for r in query('SELECT DISTINCT document_key AS key FROM training_materials WHERE document_key IS NOT NULL')],
    }


def pause():
    compose('stop', 'gateway', 'backend')


def resume():
    compose('start', '--wait', '--wait-timeout', '180', 'backend', 'gateway')


def backup(protected, ids, before):
    path = WORK / 'backups' / datetime.now(timezone.utc).strftime('%Y%m%dT%H%M%S%fZ')
    path.mkdir(parents=True)
    save(path / 'before.json', {'counts': before, 'protected': identity_snapshot(ids),
                               'immutable': immutable_snapshot(), 'identifiers': protected})
    with (path / 'database.dump').open('wb') as output:
        compose('exec', '-T', 'postgres', 'sh', '-c',
                'pg_dump --format=custom --no-owner --no-privileges -U "$POSTGRES_USER" -d "$POSTGRES_DB"', output=output)
    image = inspect('brewskill-backend-1')['Image']
    with (path / 'media.tar.gz').open('wb') as output:
        run(['docker', 'run', '--rm', '--pull', 'never', '--network', 'none', '--volumes-from',
             'brewskill-backend-1:ro', '--entrypoint', 'tar', image, '-C', '/var/lib/brewskill',
             '-czf', '-', 'avatars', 'practice-media', 'training-documents'], output=output)
    compose('cp', str(path / 'database.dump'), 'postgres:/tmp/brewskill-demo-backup.dump')
    try:
        listing = compose('exec', '-T', 'postgres', 'pg_restore', '--list', '/tmp/brewskill-demo-backup.dump')
        (path / 'database.catalog.txt').write_bytes(listing)
        compose('exec', '-T', 'postgres', 'pg_restore', '--file=/dev/null', '/tmp/brewskill-demo-backup.dump')
    finally:
        compose('exec', '-T', 'postgres', 'rm', '/tmp/brewskill-demo-backup.dump')
    inventory = {}
    with tarfile.open(path / 'media.tar.gz', 'r:gz') as archive:
        for member in archive.getmembers():
            require(not member.issym() and not member.islnk(), 'Media backup contains a symlink; review storage.')
            if member.isfile():
                require(member.name.split('/')[0] in KEY_PATTERNS and '..' not in Path(member.name).parts,
                        'Unexpected archive path.')
                inventory[member.name] = hashlib.sha256(archive.extractfile(member).read()).hexdigest()
    save(path / 'media-inventory.json', inventory)
    save(path / 'checksums.json', {name: digest(path / name) for name in ('database.dump', 'media.tar.gz', 'before.json')})
    print(f'Recoverable backup: {path}', flush=True)
    return path


def cleanup(ids, snapshot, order):
    require(set(order) == TABLES - SYSTEM_TABLES and len(order) == len(set(order)),
            'Cleanup order must contain only the reviewed data tables.')
    # Comparison is performed before opening the destructive transaction; services are paused.
    require(identity_snapshot(ids) == snapshot,
            'Protected accounts changed during backup.')
    statements = ['BEGIN;', 'SET CONSTRAINTS ALL DEFERRED;',
                  'LOCK TABLE ' + ','.join(order) + ' IN EXCLUSIVE MODE;']
    for table in order:
        condition = ''
        if table in USER_SCOPED:
            condition = f' WHERE {USER_SCOPED[table]} NOT IN ({ids})'
            if table == 'identity_email_challenges':
                condition += ' OR user_id IS NULL'
        elif table == 'identity_refresh_tokens':
            condition = f' WHERE session_id IN (SELECT id FROM identity_refresh_sessions WHERE user_id NOT IN ({ids}))'
        statements.append(f'DELETE FROM {table}{condition};')
    statements.append('COMMIT;')
    sql('\n'.join(statements))


def remove_old_media(media):
    paths = []
    for folder, keys in media.items():
        for key in keys:
            require(re.fullmatch(KEY_PATTERNS[folder], key), 'Unrecognized old media key; do not delete.')
            paths.append('/var/lib/brewskill/' + folder + '/' + key)
    if paths:
        image = inspect('brewskill-backend-1')['Image']
        # Exact files only: never recursive, never directory enumeration or shell interpolation.
        run(['docker', 'run', '--rm', '-i', '--pull', 'never', '--network', 'none', '--volumes-from',
             'brewskill-backend-1', '--entrypoint', 'sh', image, '-c',
             'while IFS= read -r f; do [ ! -L "$f" ] || exit 9; if [ -f "$f" ]; then rm -- "$f" || exit; fi; done'],
            data=('\n'.join(paths) + '\n').encode())
    return len(paths)


class Api:
    def __init__(self, username=None, password=None):
        self.opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))
        self.username, self.password = username, password
        self.token, self.expiry = None, 0

    def call(self, method, path, body=None, *, headers=None, raw=False, auth=True, _retry=0):
        require(path.startswith('/') and not path.startswith('//'), 'Use local API-relative URLs.')
        if self.token and time.monotonic() > self.expiry and auth:
            self.login()
        request_headers = {'Accept': 'application/json', **(headers or {})}
        if auth and self.token:
            request_headers['Authorization'] = 'Bearer ' + self.token
        if isinstance(body, (dict, list)):
            body = json.dumps(body).encode()
            request_headers['Content-Type'] = 'application/json'
        request = urllib.request.Request(BASE + path, data=body, method=method, headers=request_headers)
        try:
            with self.opener.open(request, timeout=60) as response:
                value = response.read()
                return value if raw else json.loads(value)['data']
        except urllib.error.HTTPError as error:
            if error.code == 429 and _retry < 4:
                delay = max(1, int(error.headers.get('Retry-After', '60')))
                require(delay <= 600, 'Rate limit requires a longer pause; retry preparation later.')
                print(f'Respecting API rate limit: waiting {delay} seconds.', flush=True)
                remaining = delay
                while remaining:
                    interval = min(30, remaining)
                    time.sleep(interval)
                    remaining -= interval
                return self.call(method, path, body, headers=request_headers, raw=raw, auth=auth, _retry=_retry + 1)
            details = error.read().decode('utf-8', errors='replace')
            try:
                message = json.loads(details).get('message', 'Request rejected')
            except json.JSONDecodeError:
                message = 'Request rejected'
            raise RuntimeError(f'{method} {path}: HTTP{error.code}: {message}') from None

    def post_auth(self, path, body, headers=None):
        csrf = self.call('GET', '/auth/csrf', auth=False)
        return self.call('POST', path, body, headers={csrf['headerName']: csrf['token'], **(headers or {})}, auth=False)

    def accept_login(self, value):
        self.token = value.get('accessToken')
        self.expiry = time.monotonic() + max(0, value.get('expiresIn', 300) - 30)
        return value

    def login(self):
        return self.accept_login(self.post_auth('/auth/login', {'identifier': self.username, 'password': self.password}))

    def multipart(self, path, fields, media):
        boundary = 'BrewSkillDemoMultipartBoundary'
        chunks = []
        for key, value in fields.items():
            chunks.append(f'--{boundary}\r\nContent-Disposition: form-data; name="{key}"\r\n\r\n{value}\r\n'.encode())
        file = WORK / 'media' / media['file']
        content_type = media.get('type', 'image/jpeg')
        chunks.extend([f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="{file.name}"\r\nContent-Type: {content_type}\r\n\r\n'.encode(),
                       file.read_bytes(), f'\r\n--{boundary}--\r\n'.encode()])
        return self.call('POST', path, b''.join(chunks), headers={'Content-Type': 'multipart/form-data; boundary=' + boundary})


def assets():
    for media in ALL_MEDIA:
        path = WORK / 'media' / media['file']
        if not path.exists():
            path.parent.mkdir(parents=True, exist_ok=True)
            with urllib.request.urlopen(urllib.request.Request(media['url'], headers={'User-Agent': 'BrewSkillLocalDemo/1.0'}), timeout=60) as response:
                path.write_bytes(response.read(50 * 1024 * 1024 + 1))
        header = path.read_bytes()[:16]
        valid = header[4:8] == b'ftyp' if media.get('type') == 'video/mp4' else header.startswith(b'\xff\xd8\xff')
        require(path.stat().st_size <= 50 * 1024 * 1024 and digest(path) == media['sha256'] and valid,
                'Media bytes changed; verify provenance again.')
    require((ROOT / 'docs/demo/materials/reference-brief.pdf').is_file(), 'Generate and inspect the reference PDF before apply.')


def registration(admin):
    sessions, identities = {}, {}
    existing = {row['username']: row for row in query('SELECT username,full_name,email,status FROM users')}
    for username, name, role in CONTENT['accounts']:
        api = Api(username, '123456789')
        if username in existing:
            require(existing[username] == {'username': username, 'full_name': name,
                    'email': username + '@example.com', 'status': 'ACTIVE'}, 'Existing account does not match the demo manifest.')
        else:
            api.post_auth('/auth/register', {'username': username, 'fullName': name, 'email': username + '@example.com', 'password': api.password})
        state = api.login()
        choice = 'MANAGER' if role in ('PENDING', 'REJECTED') else role
        selected = state
        already_rejected = role == 'REJECTED' and (state.get('approval') or {}).get('status') == 'REJECTED'
        if not state.get('accessToken') and state['onboardingStatus'] == 'NOT_SELECTED' and not already_rejected:
            selected = api.accept_login(api.post_auth('/auth/onboarding/roles', {'roles': [choice]},
                                                      {'X-Onboarding-Token': state['onboardingToken']}))
        if role in ('MANAGER', 'REJECTED') and selected['onboardingStatus'] == 'PENDING_APPROVAL':
            request = selected['approval']
            action = 'approve' if role == 'MANAGER' else 'reject'
            admin.call('POST', f"/auth/manager-requests/{request['id']}/{action}",
                       {'reason': 'Local demonstration: reviewed the fictional applicant responsibilities and onboarding record.'})
            selected = api.login()
        if role not in ('PENDING', 'REJECTED'):
            require(selected.get('accessToken') and selected['user']['assignedRoles'] == [role], 'Unexpected completed demo role.')
            identities[username] = selected['user']['userId']
            sessions[username] = api
        else:
            require(selected['onboardingStatus'] == ('PENDING_APPROVAL' if role == 'PENDING' else 'NOT_SELECTED'),
                    'Unexpected demo applicant state.')
        print(f'Prepared account: {username} ({role})', flush=True)
    return sessions, identities


def catalogue(manager):
    skills = {}
    for group in CONTENT['groups']:
        sources = ' References: ' + ', '.join(group['sources']) + ' (see the local demo source register).'
        created = manager.call('POST', '/competency/groups', {'name': group['name'], 'description': group['description'] + sources})
        for skill in group['skills']:
            criteria = []
            for name, description in skill['criteria']:
                criteria.append({'name': name, 'description': description + ' Internal criterion; sources: ' + ', '.join(group['sources']) + '.',
                                 'scoringGuide': [
                                     {'minimum': 0, 'maximum': 60, 'level': 'Needs coaching', 'description': 'The required observation or explanation is missing, inaccurate or incomplete.'},
                                     {'minimum': 60, 'maximum': 80, 'level': 'Developing', 'description': 'The criterion is partly demonstrated; trainer prompts or corrections are still required.'},
                                     {'minimum': 80, 'maximum': 100, 'level': 'Independent', 'description': 'The stated criterion is demonstrated clearly and independently, with its evidence limits acknowledged.'}]})
            skills[skill['key']] = manager.call('POST', f"/competency/groups/{created['id']}/skills",
                                               {'name': skill['name'], 'scoringScale': 'ZERO_TO_HUNDRED', 'criteria': criteria})
    return skills


def programs(manager, identities, baristas, skills):
    today = datetime.now(timezone.utc).date()
    core = [skills[m['key']]['id'] for m in CONTENT['media']]
    specifications = [
        ('Barista Foundations - Morning Team', 'dat123', baristas[:4], core, 10),
        ('Barista Foundations - Afternoon Team', 'ha123', baristas[4:8], core, 14),
        ('Barista Foundations - Weekend Team', 'tuan123', baristas[8:], core, 2),
        ('Sensory Calibration Workshop', 'ha123', baristas, [skills[s['key']]['id'] for s in CONTENT['groups'][4]['skills']], -1),
        ('Coffee Origins and Traceability', 'tuan123', baristas[:4], [skills[s['key']]['id'] for s in CONTENT['groups'][0]['skills']], 7),
        ('Equipment Care Essentials', 'dat123', baristas[4:8], [skills[s['key']]['id'] for s in CONTENT['groups'][5]['skills']], 7),
        ('Service Team Coaching', 'dat123', [], [skills[s['key']]['id'] for s in CONTENT['groups'][6]['skills']], 21),
    ]
    result = []
    for i, (name, trainer, cohort, required, days) in enumerate(specifications):
        program = manager.call('POST', '/training-programs', {'name': name,
            'description': 'Independent BrewSkill coaching. All performance records are illustrative fictional scenarios; photos are credited reference artifacts. Theory and practical coaching are distinct; no external accreditation.',
            'assignedTrainerId': identities[trainer], 'baristaIds': cohort, 'skillIds': required,
            'startDate': str(today - timedelta(days=7)), 'targetDate': str(today + timedelta(days=days)), 'draft': i == 6})
        source = CONTENT['groups'][[1, 2, 3, 4, 0, 5, 6][i]]
        for category, title, text, url in [
            ('THEORY_NOTE', 'Coaching scope and evidence boundaries', source['description'] + '\nPractical activities are supervised in person. Review the listed criteria; document observations without inventing unseen measurements.', None),
            ('REFERENCE_LINK', 'Verified reading: ' + source['sources'][0], 'Background reading; follow the actual equipment instructions. BrewSkill assessment thresholds are internal policies.', CONTENT['sources'][source['sources'][0]]),
            ('PDF_DOCUMENT', 'BrewSkill independent reference brief', 'Original local reference and source register. No external certification claim.', None)]:
            program = manager.call('GET', f"/training-programs/{program['id']}")
            material = manager.call('POST', f"/training-programs/{program['id']}/materials", {'version': program['version'],
                'title': title, 'category': category, 'content': text, 'referenceUrl': url, 'programSkillId': None})
            if category == 'PDF_DOCUMENT':
                pdf = ROOT / 'docs/demo/materials/reference-brief.pdf'
                program = manager.call('GET', f"/training-programs/{program['id']}")
                manager.call('PUT', f"/training-programs/{program['id']}/materials/{material['id']}/document?version={program['version']}&filename=reference-brief.pdf",
                             pdf.read_bytes(), headers={'Content-Type': 'application/pdf'})
        result.append({'id': program['id'], 'trainer': trainer, 'cohort': cohort})
    return result


def transition(manager, program, action):
    current = manager.call('GET', f"/training-programs/{program['id']}")
    return manager.call('POST', f"/training-programs/{program['id']}/lifecycle", {'version': current['version'], 'action': action})


def performances(sessions, identities, skills, programs_list):
    users = [u for u, _, role in CONTENT['accounts'] if role == 'BARISTA']
    records, scores = [], []
    for index, username in enumerate(users):
        program = next(p for p in programs_list[:3] if identities[username] in p['cohort'])
        owner, trainer = sessions[username], sessions[program['trainer']]
        rounds = 3 if index < 9 else 2
        for j in range(rounds):
            media = CONTENT['media'][j]
            score = [84, 88, 92][j] if index < 6 else [54, 62, 68][j]
            records.append(evidence(owner, trainer, program, skills[media['key']], media, score, 'First coaching round'))
            scores.append(score)
    # Genuine successive submissions, never synthetic timestamps or derived SQL writes.
    for index in [0, 1, 2, 6, 7, 8]:
        username = users[index]
        program = next(p for p in programs_list[:3] if identities[username] in p['cohort'])
        media = CONTENT['media'][0]
        records.append(evidence(sessions[username], sessions[program['trainer']], program,
                                skills[media['key']], media, 94 if index < 3 else 76, 'Follow-up coaching round'))
    for index in range(6):
        username = users[index]
        program = next(p for p in programs_list[:3] if identities[username] in p['cohort'])
        for draft in (False, True):
            media = CONTENT['media'][(index + int(draft)) % 3]
            records.append(evidence(sessions[username], None, program, skills[media['key']], media, None,
                                    'Reflection awaiting review' if not draft else 'Work in progress', draft=draft))
    return records


def evidence(owner, trainer, program, skill, media, score, round_name, draft=False):
    notes = ('Illustrative demo evidence, not actual performance by the named account holder. '
             f'{round_name}. The unchanged reference photograph supports only visible artifact observations; '
             'it cannot establish hidden measurements or process safety. Credit: ' + media['credit'])
    row = owner.multipart('/practice/drafts' if draft else '/practice/evidence',
                          {'programId': program['id'], 'skillId': skill['id'], 'notes': notes}, media)
    if trainer:
        pending = trainer.call('GET', f"/practice/pending/{row['id']}")
        criteria = pending['criteria']
        total = sum(score for _ in criteria) / len(criteria)
        feedback = ('Fictional coaching scenario, not a judgement of the real account holder. '
                    f'{round_name}: ' + ('The criterion observations are clear and independently explained. Keep the recipe and evidence limitations explicit.'
                    if score >= 80 else 'The artifact is identified, but the explanation needs more precise observations. Repeat the comparison, document the missing detail and review it with the trainer.') +
                    ' The photograph is illustrative; no unseen temperature, hygiene or extraction measurement is inferred.')
        trainer.call('POST', '/assessments/submit', {'evidenceId': row['id'], 'totalScore': total, 'feedback': feedback,
                     'criterionScores': [{'criterionId': c['id'], 'scoreValue': score} for c in criteria]})
    return {'id': row['id'], 'owner': owner.username, 'program': program['id'], 'media': media['file'],
            'state': 'ASSESSED' if trainer else 'DRAFT' if draft else 'PENDING'}


def video_evidence(manager, sessions, identities, skills, programs_list):
    """Attach one licensed reference clip through the existing scoped pending workflow."""
    media = CONTENT['extraMedia'][0]
    program = programs_list[2]
    skill_id = skills[media['key']]['id']
    current = manager.call('GET', f"/training-programs/{program['id']}")
    if skill_id not in {s['skillId'] for s in current['skills']}:
        manager.call('PUT', f"/training-programs/{program['id']}", {
            'name': current['name'], 'description': current['description'], 'targetDate': current['targetDate'],
            'startDate': current['startDate'], 'version': current['version'],
            'assignedTrainerId': current['assignedTrainer']['id'],
            'skillIds': [s['skillId'] for s in current['skills']] + [skill_id],
            'baristaIds': [b['userId'] for b in current['baristas']],
        })
    owner = sessions['ngoc123']
    require(identities['ngoc123'] in program['cohort'], 'Video owner is outside the assigned cohort.')
    # Makes an interrupted addon safe to resume without another upload.
    for row in owner.call('GET', '/practice/history'):
        if row['skillId'] == skill_id and '29101495' in (row.get('notes') or ''):
            return {'id': row['id'], 'owner': 'ngoc123', 'program': program['id'], 'media': media['file'], 'state': 'PENDING'}
    notes = ('Illustrative demo reference video, not performance by the named account holder. '
             'Observe the steaming equipment and pitcher; ingredient handling, cleaning and calibrated temperature '
             'are not established by this clip. Pending trainer discussion; no performance score has been inferred. Credit: ' + media['credit'])
    row = owner.multipart('/practice/evidence', {'programId': program['id'], 'skillId': skill_id, 'notes': notes}, media)
    return {'id': row['id'], 'owner': 'ngoc123', 'program': program['id'], 'media': media['file'], 'state': 'PENDING'}


def verify_preservation(state):
    before = json.loads((Path(state['backup']) / 'before.json').read_text(encoding='utf-8'))
    ids = ','.join(str(row['id']) for row in before['identifiers'])
    require(identity_snapshot(ids) == before['protected'], 'Retained profile, credentials, OAuth or roles changed.')
    current = immutable_snapshot()
    original = before['immutable']
    require(all(current[key] == original[key] for key in ('flyway', 'constraints', 'triggers')),
            'Schema, migration or security constraint changed.')
    require(current['audit'][:len(original['audit'])] == original['audit'], 'Retained audit history changed.')


def verify(admin, sessions, identities, state):
    verify_preservation(state)
    results = {'health': Api().call('GET', '/health'), 'accounts': 0, 'media': 0}
    for username, api in sessions.items():
        api.login()
        current = api.call('GET', '/auth/me')
        require(current['userId'] == identities[username], 'Unexpected authenticated identity.')
        results['accounts'] += 1
    for username, _, role in CONTENT['accounts']:
        if role in ('PENDING', 'REJECTED'):
            restricted = Api(username, '123456789').login()
            require(not restricted.get('accessToken') and restricted['onboardingStatus'] ==
                    ('PENDING_APPROVAL' if role == 'PENDING' else 'NOT_SELECTED'), 'Unexpected applicant access.')
            results['accounts'] += 1
    manager = sessions['phuong123']
    eligible = manager.call('GET', '/certificates/eligible')
    expected_eligible = {identities[u] for u in ('an123', 'binh123', 'chau123', 'dung123', 'giang123', 'hanh123')}
    actual_eligible = {r['userId'] for r in eligible}
    require(len(eligible) == 6 and actual_eligible == expected_eligible,
            'Unexpected calculated certification eligibility.')
    require(not query('SELECT a.user_id FROM analytics a WHERE abs(a.competency_score-'
                      '(SELECT avg(total_score) FROM assessments s WHERE s.barista_id=a.user_id))>0.000001'),
            'Stored competency averages disagree with assessment totals.')
    require(not query('SELECT a.id FROM assessments a JOIN criterion_scores c ON c.assessment_id=a.id '
                      'GROUP BY a.id HAVING abs(a.total_score-avg(c.score_value))>0.000001'), 'Submitted score/criterion mismatch.')
    for record in state['evidence']:
        blob = sessions[record['owner']].call('GET', f"/practice/evidence/{record['id']}/media", raw=True)
        expected = next(m['sha256'] for m in ALL_MEDIA if m['file'] == record['media'])
        require(hashlib.sha256(blob).hexdigest() == expected, 'Stored evidence bytes changed.')
        results['media'] += 1
    sample = state['evidence'][0]
    responsible = next(p['trainer'] for p in state['programs'] if p['id'] == sample['program'])
    sessions[responsible].call('GET', f"/practice/evidence/{sample['id']}/media", raw=True)
    unrelated = next(u for u in ('dat123', 'ha123', 'tuan123') if u != responsible)
    try:
        sessions[unrelated].call('GET', f"/practice/evidence/{sample['id']}/media", raw=True)
        raise RuntimeError('An unrelated Trainer read scoped evidence.')
    except RuntimeError as error:
        require('HTTP403' in str(error) or 'HTTP404' in str(error), str(error))
    stranger = sessions['ngoc123']
    try:
        stranger.call('GET', f"/practice/evidence/{sample['id']}/media", raw=True)
        raise RuntimeError('Foreign Barista unexpectedly read private evidence.')
    except RuntimeError as error:
        require('HTTP403' in str(error) or 'HTTP404' in str(error), str(error))
    try:
        Api().call('GET', f"/practice/evidence/{sample['id']}/media", raw=True)
        raise RuntimeError('Anonymous private media access succeeded.')
    except RuntimeError as error:
        require('HTTP401' in str(error) or 'HTTP403' in str(error), str(error))
    for program in state['programs']:
        if program != state['programs'][-1]:
            progress = manager.call('GET', f"/training-programs/{program['id']}/progress")
            require(progress['available'], 'Program progress is unexpectedly unavailable.')
            definition = manager.call('GET', f"/training-programs/{program['id']}")
            required = definition['competencyCount']
            for member in progress['baristas']:
                # Management intentionally receives aggregate counts, not self-only skill rows.
                require(member['assessedSkills'] + member['pendingSkills'] + member['remainingSkills'] == required,
                        'Program progress categories do not cover its required skills.')
                require(abs(member['percentage'] - 100 * member['assessedSkills'] / required) < 0.000001,
                        'Program percentage disagrees with the distinct required-skill count.')
        materials = manager.call('GET', f"/training-programs/{program['id']}/materials")
        pdf = next(m for m in materials if m['category'] == 'PDF_DOCUMENT')
        require(manager.call('GET', f"/training-programs/{program['id']}/materials/{pdf['id']}/document", raw=True) ==
                (ROOT / 'docs/demo/materials/reference-brief.pdf').read_bytes(), 'PDF storage mismatch.')
    latest = query("SELECT DISTINCT ON (a.barista_id,e.skill_id) a.barista_id,e.skill_id,s.group_id,a.id,"
                   "(SELECT avg(score_value) FROM criterion_scores WHERE assessment_id=a.id) AS score "
                   "FROM assessments a JOIN practice_evidence e ON e.id=a.evidence_id "
                   "JOIN competency_skills s ON s.id=e.skill_id WHERE e.status='ASSESSED' "
                   "ORDER BY a.barista_id,e.skill_id,a.assessment_date DESC,a.id DESC")
    for username, _, role in CONTENT['accounts']:
        if role == 'BARISTA':
            profile = sessions[username].call('GET', '/analytics/my-profile')
            selected = [row for row in latest if row['barista_id'] == identities[username]]
            groups = {}
            for row in selected:
                groups.setdefault(row['group_id'], []).append(float(row['score']))
            expected = round(sum(round(sum(values) / len(values), 2) for values in groups.values()) / len(groups), 2)
            require(abs(profile['overallScore'] - expected) < 0.000001 and
                    profile['assessedSkillCount'] == len(selected) and
                    profile['skillGapCount'] == sum(row['score'] < 80 for row in selected),
                    'Latest-skill competency profile disagrees with assessment criteria.')
            recommendations = sessions[username].call('GET', '/recommendations/my-recommendations')
            require(len(recommendations['items']) == profile['skillGapCount'], 'Recommendations do not match skill gaps.')
    for trainer in ('dat123', 'ha123', 'tuan123'):
        sessions[trainer].call('GET', '/practice/pending')
        sessions[trainer].call('GET', '/analytics/baristas')
    manager.call('GET', '/analytics/overview')
    admin.call('GET', '/users')
    require(query("SELECT count(*) AS n FROM user_roles WHERE role='ADMIN'")[0]['n'] == 1,
            'Administrator invariant failed.')
    require(query('SELECT role,count(*) AS n FROM user_roles GROUP BY role ORDER BY role') ==
            [{'role': 'ADMIN', 'n': 1}, {'role': 'BARISTA', 'n': 12}, {'role': 'MANAGER', 'n': 2}, {'role': 'TRAINER', 'n': 3}],
            'Unexpected team role totals.')
    require(query('SELECT status,count(*) AS n FROM manager_role_requests GROUP BY status ORDER BY status') ==
            [{'status': 'APPROVED', 'n': 1}, {'status': 'PENDING', 'n': 2}, {'status': 'REJECTED', 'n': 1}],
            'Unexpected manager request states.')
    require(not query("SELECT conname FROM pg_constraint WHERE connamespace='public'::regnamespace AND NOT convalidated"),
            'An unvalidated database constraint was found.')
    expected_counts = {'users': 21, 'competency_groups': 7, 'competency_skills': 21,
                       'competency_criteria': 63, 'training_programs': 7, 'training_materials': 21,
                       'practice_evidence': 50, 'assessments': 37, 'criterion_scores': 111,
                       'certificates': 6, 'manager_role_requests': 4}
    results['counts'] = counts()
    require(all(results['counts'][table] == number for table, number in expected_counts.items()),
            'Unexpected final dataset counts.')
    require(query("SELECT status,count(*) AS n FROM practice_evidence GROUP BY status ORDER BY status") ==
            [{'status': 'ASSESSED', 'n': 37}, {'status': 'DRAFT', 'n': 6}, {'status': 'PENDING', 'n': 7}],
            'Unexpected evidence states.')
    return results


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apply', action='store_true')
    parser.add_argument('--verify', action='store_true')
    parser.add_argument('--replace', action='store_true')
    parser.add_argument('--confirm', default='')
    args = parser.parse_args()
    require(not (args.apply and args.verify), 'Choose apply or verify.')
    if args.apply:
        require(args.confirm == CONFIRM, 'Apply requires --confirm "' + CONFIRM + '".')
    env, protected = target()
    ids = ','.join(str(r['id']) for r in protected)
    before = counts()
    print(json.dumps({'mode': 'apply' if args.apply else 'verify' if args.verify else 'preview',
                      'protected': protected, 'currentCounts': before, 'plannedNewAccounts': len(CONTENT['accounts']),
                      'plannedGroups': 7, 'plannedSkills': 21, 'plannedCriteria': 63,
                      'auditPolicy': 'Preserve every existing immutable audit record; no audit FK blocks deletion.'}, indent=2), flush=True)
    marker = WORK / 'state.json'
    if not args.apply and not args.verify:
        return
    admin_password = os.environ.get('BREWSKILL_DEMO_ADMIN_PASSWORD') or env.get('AUTH_BOOTSTRAP_PASSWORD')
    require(admin_password, 'Provide BREWSKILL_DEMO_ADMIN_PASSWORD for existing admin123; no credential is changed.')
    admin = Api('admin123', admin_password)
    admin.login()
    require(admin.call('GET', '/auth/me')['assignedRoles'] == ['ADMIN'], 'Administrator authentication failed.')
    old_state = json.loads(marker.read_text()) if marker.exists() else None
    if args.verify or old_state and old_state.get('complete') and not args.replace:
        require(old_state and old_state['version'] == CONTENT['version'], 'No matching prepared dataset. Preview or explicitly replace.')
        sessions = {}
        identities = old_state['identities']
        for username in identities:
            sessions[username] = Api(username, '123456789')
        results = verify(admin, sessions, identities, old_state)
        save(WORK / 'verification.json', results)
        old_state['complete'] = True
        old_state['finalCounts'] = results['counts']
        save(marker, old_state)
        print('Existing complete dataset verified; no replacement or duplicate insertion.', flush=True)
        return
    assets()
    protected_snapshot = identity_snapshot(ids)
    immutable = immutable_snapshot()
    order = cleanup_order()
    old_media = media_to_remove(ids)
    for folder, keys in old_media.items():
        require(all(re.fullmatch(KEY_PATTERNS[folder], k) for k in keys), 'Unknown media key: review before deleting.')
    resume_accounts = old_state and not old_state.get('complete') and not args.replace
    if resume_accounts:
        require(old_state['version'] == CONTENT['version'] and
                all(before[table] == 0 for table in ('competency_groups', 'training_programs', 'practice_evidence', 'assessments', 'certificates')),
                'Partial business data needs explicit -Replace with a new backup; no automatic deletion.')
        expected_names = {row[0] for row in CONTENT['accounts']} | {r['username'] for r in protected}
        require({r['username'] for r in query('SELECT username FROM users')} <= expected_names,
                'Unexpected account prevents resuming the known demo registration phase.')
        verify_preservation(old_state)
        backup_path = Path(old_state['backup'])
        removed, removed_media = old_state['removed'], old_state['removedMedia']
    else:
        paused = False
        try:
            pause()
            paused = True
            require(identity_snapshot(ids) == protected_snapshot, 'Protected identity changed before backup.')
            before = counts()
            backup_path = backup(protected, ids, before)
            cleanup(ids, protected_snapshot, order)
            require(identity_snapshot(ids) == protected_snapshot and immutable_snapshot() == immutable,
                    'Post-cleanup protected/system snapshot mismatch. Restore from the printed backup.')
            removed = {table: before[table] - count for table, count in counts().items()}
            removed_media = remove_old_media(old_media)
            save(marker, {'complete': False, 'version': CONTENT['version'], 'backup': str(backup_path),
                          'removed': removed, 'removedMedia': removed_media})
        finally:
            if paused:
                resume()
    sessions, identities = registration(admin)
    manager = sessions['phuong123']
    skills = catalogue(manager)
    baristas = [identities[u] for u, _, role in CONTENT['accounts'] if role == 'BARISTA']
    baristas += [r['id'] for r in protected if r['email'] == '23110004@student.hcmute.edu.vn']
    prepared_programs = programs(manager, identities, baristas, skills)
    prepared_evidence = performances(sessions, identities, skills, prepared_programs)
    prepared_evidence.append(video_evidence(manager, sessions, identities, skills, prepared_programs))
    transition(manager, prepared_programs[0], 'COMPLETE')
    transition(manager, prepared_programs[4], 'COMPLETE')
    transition(manager, prepared_programs[5], 'COMPLETE')
    transition(manager, prepared_programs[5], 'ARCHIVE')
    for eligible in manager.call('GET', '/certificates/eligible'):
        manager.call('POST', '/certificates/issue', {'baristaId': eligible['userId'],
            'comments': 'Independent BrewSkill illustrative competency recognition. Fictional coaching results; not an SCA or WCC qualification.'})
    # Authentic account-management audit events, confined to a newly created demo applicant.
    applicant = query("SELECT id,authorization_version FROM users WHERE username='vy123'")[0]
    admin.call('POST', f"/users/{applicant['id']}/lock", {'version': applicant['authorization_version'], 'reason': 'Local demo: pause the fictional applicant account during onboarding review.'})
    applicant = query("SELECT id,authorization_version FROM users WHERE username='vy123'")[0]
    admin.call('POST', f"/users/{applicant['id']}/unlock", {'version': applicant['authorization_version'], 'reason': 'Local demo: onboarding review completed; restore applicant access.'})
    state = {'version': CONTENT['version'], 'complete': False, 'backup': str(backup_path), 'removed': removed,
             'removedMedia': removed_media, 'identities': identities, 'programs': prepared_programs, 'evidence': prepared_evidence}
    save(marker, state)
    require(identity_snapshot(ids) == protected_snapshot, 'Protected identity/security data changed.')
    current_immutable = immutable_snapshot()
    require(current_immutable['flyway'] == immutable['flyway'] and current_immutable['constraints'] == immutable['constraints']
            and current_immutable['triggers'] == immutable['triggers'] and
            current_immutable['audit'][:len(immutable['audit'])] == immutable['audit'], 'Immutable system history changed.')
    results = verify(admin, sessions, identities, state)
    save(WORK / 'verification.json', results)
    state['complete'] = True
    state['finalCounts'] = results['counts']
    save(marker, state)
    print(json.dumps({'complete': True, 'removed': removed, 'finalCounts': results['counts'], 'backup': str(backup_path)}, indent=2), flush=True)


if __name__ == '__main__':
    try:
        main()
    except (RuntimeError, urllib.error.URLError, OSError) as error:
        print('STOP: ' + str(error), file=sys.stderr, flush=True)
        sys.exit(1)
