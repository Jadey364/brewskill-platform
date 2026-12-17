export const libraryPath = role => `/workspace/${role.toLowerCase()}/training/learning-resources`
export const readable = value => value?.toLowerCase().replaceAll('_', ' ').replace(/^./, character => character.toUpperCase())
