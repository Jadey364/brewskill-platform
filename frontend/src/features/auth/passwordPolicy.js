export const passwordHint = 'Use at least 8 characters, no whitespace, and at most 72 UTF-8 bytes.'
function forbidden(cp) {
  return (cp >= 9 && cp <= 13) || [0x20, 0x85, 0xA0, 0x1680, 0x2028, 0x2029, 0x202F, 0x205F, 0x3000, 0xFEFF].includes(cp)
    || (cp >= 0x2000 && cp <= 0x200A) || (cp >= 0xD800 && cp <= 0xDFFF)
}
export function validRegistrationPassword(value) {
  const characters = Array.from(value)
  return characters.length >= 8 && new TextEncoder().encode(value).length <= 72
    && characters.every(character => !forbidden(character.codePointAt(0)))
}
