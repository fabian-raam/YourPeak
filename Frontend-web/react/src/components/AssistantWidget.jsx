import { useEffect, useRef, useState } from 'react'
import Icon from './Icon'
import { askAssistant } from '../services/assistant'
import { OPEN_ASSISTANT_EVENT } from '../utils/assistantEvents'
import './AssistantWidget.css'

const STORAGE_KEY = 'yp-asistente'
const MAX_QUESTION = 500
const suggestions = [
  { icon: 'food', text: '¿Qué puedo comer antes de entrenar?' },
  { icon: 'food', text: '¿Qué ceno evitando los alimentos de mi lista?' },
  { icon: 'dumbbell', text: '¿Cómo hago una sentadilla con buena técnica?' },
  { icon: 'activity', text: '¿Cuánto debo descansar entre series?' },
]

// La conversación solo vive en esta pestaña; si el almacenamiento falla, empieza vacía.
function loadMessages() {
  try {
    const saved = JSON.parse(sessionStorage.getItem(STORAGE_KEY) || '[]')
    return Array.isArray(saved) ? saved.filter(item => item && typeof item.text === 'string') : []
  } catch {
    return []
  }
}

function saveMessages(messages) {
  try { sessionStorage.setItem(STORAGE_KEY, JSON.stringify(messages.slice(-40))) } catch { /* sin almacenamiento */ }
}

/** Párrafos y listas con guion del texto plano que devuelve el asistente. */
function FormattedText({ text }) {
  const blocks = []
  text.split('\n').forEach(raw => {
    const line = raw.trim()
    if (!line) { blocks.push(null); return }
    const item = line.match(/^[-•*]\s+(.*)$/)
    const last = blocks[blocks.length - 1]
    if (item) {
      if (Array.isArray(last)) last.push(item[1])
      else blocks.push([item[1]])
    } else if (typeof last === 'string') {
      blocks[blocks.length - 1] = `${last} ${line}`
    } else {
      blocks.push(line)
    }
  })
  return blocks.filter(block => block !== null).map((block, index) => Array.isArray(block)
    ? <ul key={index}>{block.map((entry, i) => <li key={i}>{entry}</li>)}</ul>
    : <p key={index}>{block}</p>)
}

/** Botón flotante con el chat de alimentación y ejercicio. */
export default function AssistantWidget({ user, onExpired, raised = false }) {
  const [open, setOpen] = useState(false)
  const [messages, setMessages] = useState(loadMessages)
  const [question, setQuestion] = useState('')
  const [sending, setSending] = useState(false)
  const [remaining, setRemaining] = useState(null)
  const list = useRef(null)
  const input = useRef(null)
  const launcher = useRef(null)
  const pending = useRef(null)

  useEffect(() => { saveMessages(messages) }, [messages])
  useEffect(() => {
    if (open) list.current?.scrollTo({ top: list.current.scrollHeight, behavior: 'smooth' })
  }, [messages, sending, open])
  useEffect(() => { if (open) input.current?.focus() }, [open])

  useEffect(() => {
    const onOpen = event => {
      setOpen(true)
      const pregunta = event.detail?.pregunta
      if (pregunta) pending.current = pregunta
    }
    window.addEventListener(OPEN_ASSISTANT_EVENT, onOpen)
    return () => window.removeEventListener(OPEN_ASSISTANT_EVENT, onOpen)
  })

  // Una pregunta enviada desde otra pantalla se manda en cuanto el panel está abierto.
  useEffect(() => {
    if (open && pending.current && !sending) {
      const pregunta = pending.current
      pending.current = null
      send(pregunta)
    }
  })

  useEffect(() => {
    if (!open) return undefined
    const onKey = event => {
      if (event.key === 'Escape') { setOpen(false); launcher.current?.focus() }
    }
    document.addEventListener('keydown', onKey)
    return () => document.removeEventListener('keydown', onKey)
  }, [open])

  async function send(text, base = messages) {
    const pregunta = text.trim()
    if (!pregunta || sending) return
    // Solo los pares pregunta-respuesta válidos forman parte del contexto que se envía.
    const historial = base.filter((item, i) => item.role === 'user'
      ? base[i + 1]?.role === 'assistant' && !base[i + 1].error && base[i + 1].onTopic !== false
      : !item.error && item.onTopic !== false)
      .slice(-12).map(item => ({ rol: item.role === 'user' ? 'usuario' : 'asistente', texto: item.text }))
    setMessages([...base, { role: 'user', text: pregunta }])
    setQuestion('')
    setSending(true)
    try {
      const data = await askAssistant(pregunta, historial)
      setRemaining({ left: data.consultasRestantesHoy, limit: data.limiteDiario })
      setMessages(previous => [...previous, { role: 'assistant', text: data.respuesta, onTopic: data.enTema }])
    } catch (err) {
      if (err.status === 401) { onExpired(); return }
      setMessages(previous => [...previous, { role: 'assistant', text: err.message, error: true, retry: pregunta }])
    } finally {
      setSending(false)
      input.current?.focus()
    }
  }

  // Quita la pregunta fallida y su error, y la vuelve a enviar.
  function retry(index) {
    send(messages[index].retry, messages.filter((_, i) => i !== index && i !== index - 1))
  }

  function reset() {
    setMessages([])
    setQuestion('')
    input.current?.focus()
  }

  const empty = messages.length === 0

  return <>
    {open && <section className={`aw-panel${raised ? ' is-raised' : ''}`} role="dialog" aria-label="Coach Your Peak">
      <header className="aw-head">
        <span className="aw-avatar" aria-hidden="true"><Icon name="sparkles" /></span>
        <div>
          <h2>Coach Your Peak</h2>
          <p><span className="aw-dot" aria-hidden="true" /> Alimentación y ejercicio</p>
        </div>
        {!empty && <button type="button" className="aw-icon" onClick={reset} disabled={sending} aria-label="Nueva conversación" title="Nueva conversación">
          <Icon name="refresh" />
        </button>}
        <button type="button" className="aw-icon" onClick={() => { setOpen(false); launcher.current?.focus() }} aria-label="Cerrar coach">
          <Icon name="close" />
        </button>
      </header>

      <div className="aw-messages" ref={list} aria-live="polite">
        {empty ? <div className="aw-welcome">
          <h3>Hola{user?.nombre ? `, ${user.nombre}` : ''}. ¿En qué te ayudo?</h3>
          <p>Pregúntame sobre comidas, macronutrientes, hidratación, técnica de ejercicios o recuperación.
            Tengo en cuenta tu perfil y tu lista de alergias y preferencias.</p>
          <div className="aw-suggestions">
            {suggestions.map(item => <button type="button" key={item.text} onClick={() => send(item.text)} disabled={sending}>
              <Icon name={item.icon} /> {item.text}
            </button>)}
          </div>
        </div> : messages.map((message, index) => <div key={index}
          className={`aw-msg ${message.role === 'user' ? 'is-user' : 'is-bot'}${message.error ? ' is-error' : ''}${message.onTopic === false ? ' is-off' : ''}`}>
          <div className="aw-bubble">
            {message.role === 'user' ? <p>{message.text}</p> : <FormattedText text={message.text} />}
            {message.error && message.retry && <button type="button" className="aw-retry" onClick={() => retry(index)} disabled={sending}>
              <Icon name="refresh" /> Reintentar
            </button>}
          </div>
        </div>)}
        {sending && <div className="aw-msg is-bot">
          <div className="aw-bubble aw-typing" role="status" aria-label="El coach está escribiendo"><i /><i /><i /></div>
        </div>}
      </div>

      <form className="aw-form" onSubmit={event => { event.preventDefault(); send(question) }}>
        <label htmlFor="aw-input" className="sr-only">Tu pregunta</label>
        <textarea id="aw-input" ref={input} rows={1} maxLength={MAX_QUESTION} value={question} disabled={sending}
          placeholder="Pregunta sobre alimentación o ejercicio…"
          onChange={event => setQuestion(event.target.value)}
          onKeyDown={event => {
            if (event.key === 'Enter' && !event.shiftKey && !event.nativeEvent.isComposing) {
              event.preventDefault(); send(question)
            }
          }} />
        <button type="submit" className="aw-send" disabled={sending || !question.trim()} aria-label="Enviar pregunta">
          <Icon name="arrow" />
        </button>
      </form>
      <p className="aw-foot">
        {remaining ? `Te quedan ${remaining.left} de ${remaining.limit} consultas hoy · ` : ''}
        No reemplaza a un médico ni a un nutricionista.
      </p>
    </section>}

    <button type="button" ref={launcher} className={`aw-launcher${open ? ' is-open' : ''}${raised ? ' is-raised' : ''}`}
      aria-expanded={open} aria-label={open ? 'Cerrar coach' : 'Abrir coach de alimentación y ejercicio'}
      onClick={() => setOpen(value => !value)}>
      <Icon name={open ? 'close' : 'sparkles'} />
      {!open && <span>Coach IA</span>}
    </button>
  </>
}
