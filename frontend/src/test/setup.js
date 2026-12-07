import { afterEach } from "vitest";
import { cleanup } from "@testing-library/react";

// jsdom lacks native dialog methods. Browser checks verify real modal behavior.
if (!HTMLDialogElement.prototype.showModal) {
  HTMLDialogElement.prototype.showModal = function () {
    this.setAttribute("open", "");
  };
  HTMLDialogElement.prototype.close = function () {
    this.removeAttribute("open");
  };
}
afterEach(cleanup);

/**
 * Node 22+ defines an experimental global localStorage/sessionStorage accessor that
 * returns undefined (and warns) without --localstorage-file; in this jsdom setup it
 * shadows window's storage too.
 *
 * Repair: prefer a genuine Storage instance and merely alias the globals to it.
 * Only when none is reachable, install a fallback whose methods live on
 * Storage.prototype — so tests that simulate blocked storage with
 * vi.spyOn(Storage.prototype, ...) still intercept every access.
 * Test-only: no product code and no assertion is changed.
 */
const storageBacking = new WeakMap();

function backingFor(target) {
  let store = storageBacking.get(target);
  if (!store) {
    store = new Map();
    storageBacking.set(target, store);
  }
  return store;
}

function installPrototypeStorage() {
  const method = (key, fn) =>
    Object.defineProperty(Storage.prototype, key, {
      value: fn,
      writable: true,
      configurable: true,
    });

  method("getItem", function (key) {
    const store = backingFor(this),
      k = String(key);
    return store.has(k) ? store.get(k) : null;
  });
  method("setItem", function (key, value) {
    backingFor(this).set(String(key), String(value));
  });
  method("removeItem", function (key) {
    backingFor(this).delete(String(key));
  });
  method("clear", function () {
    backingFor(this).clear();
  });
  method("key", function (index) {
    return [...backingFor(this).keys()][index] ?? null;
  });
  Object.defineProperty(Storage.prototype, "length", {
    configurable: true,
    get() {
      return backingFor(this).size;
    },
  });
}

function usable(candidate) {
  try {
    return (
      !!candidate &&
      typeof candidate.getItem === "function" &&
      typeof candidate.clear === "function" &&
      typeof candidate.length === "number"
    );
  } catch {
    return false;
  }
}

function readNative(name) {
  for (const source of [
    globalThis,
    typeof window === "undefined" ? null : window,
  ]) {
    if (!source) continue;
    try {
      if (usable(source[name])) return source[name];
    } catch {
      /* shadowed accessor */
    }
  }
  return null;
}

function repairStorage(names) {
  const native = names.map(readNative);
  if (native.some((s) => !s) && typeof Storage !== "undefined")
    installPrototypeStorage();

  names.forEach((name, i) => {
    const storage =
      native[i] ??
      (typeof Storage === "undefined"
        ? null
        : Object.create(Storage.prototype));
    if (!storage) return;
    backingFor(storage);
    for (const target of [
      globalThis,
      typeof window === "undefined" ? null : window,
    ]) {
      if (!target) continue;
      try {
        Object.defineProperty(target, name, {
          value: storage,
          writable: true,
          configurable: true,
        });
      } catch {
        try {
          target[name] = storage;
        } catch {
          /* leave as-is */
        }
      }
    }
  });
}

repairStorage(["localStorage", "sessionStorage"]);
