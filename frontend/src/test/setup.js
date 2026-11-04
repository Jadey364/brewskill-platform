import { afterEach } from 'vitest'
import { cleanup } from '@testing-library/react'

// jsdom lacks native dialog methods. Browser checks verify real modal behavior.
if (!HTMLDialogElement.prototype.showModal) {
  HTMLDialogElement.prototype.showModal = function () { this.setAttribute('open', '') }
  HTMLDialogElement.prototype.close = function () { this.removeAttribute('open') }
}
afterEach(cleanup)
