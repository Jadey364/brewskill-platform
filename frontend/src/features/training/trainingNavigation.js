export function trainingReturnPath(path, role) {
  if (typeof path !== 'string') return null
  const match = /^\/workspace\/(trainer|manager)\/training\/learning-resources(?:\/[0-9]+)?$/.exec(path)
    ?? /^\/workspace\/(barista)\/training\/assigned-programs\/[0-9]+\/learning\/[0-9]+$/.exec(path)
    ?? /^\/workspace\/(barista|trainer|manager)\/training\/(?:programs(?:\/(?:new|[0-9]+(?:\/edit)?))?|assigned-programs(?:\/[0-9]+)?|assignments|tasks(?:\/[0-9]+)?)$/.exec(path)
  if (!match || role && match[1] !== role.toLowerCase()) return null
  return path
}
