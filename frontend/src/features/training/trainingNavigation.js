export function trainingReturnPath(path, role) {
  if (typeof path !== 'string') return null
  const match = /^\/workspace\/(barista|trainer|manager)\/training\/(?:programs(?:\/(?:new|[0-9]+(?:\/edit)?))?|assigned-programs(?:\/[0-9]+)?|assignments|tasks(?:\/[0-9]+)?)$/.exec(path)
  if (!match || role && match[1] !== role.toLowerCase()) return null
  return path
}
