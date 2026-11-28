export const OPEN_ASSISTANT_EVENT = 'yp:abrir-coach'

/** Abre el coach desde cualquier pantalla; si se pasa una pregunta, la envía. */
export function openAssistant(pregunta) {
  window.dispatchEvent(new CustomEvent(OPEN_ASSISTANT_EVENT, { detail: { pregunta } }))
}
