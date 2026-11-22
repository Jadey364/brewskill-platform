/** Service contract helper. It intentionally performs no network call or persistence. */
export class ModuleNotConnectedError extends Error {
  constructor(moduleName) {
    super(`${moduleName} service is not connected to an API.`)
    this.name = 'ModuleNotConnectedError'
  }
}

export function createModuleService(moduleName, operations) {
  return Object.fromEntries(operations.map(operation => [
    operation,
    async () => { throw new ModuleNotConnectedError(moduleName) },
  ]))
}
