import { useState } from 'react'
import Icon from './Icon'
import { openAssistant } from '../utils/assistantEvents'
import { addExclusion, removeExclusion, suggestMeals } from '../services/nutrition'
import './NutritionPreferences.css'

const moments = [
  { id: '', label: 'Ahora' },
  { id: 'DESAYUNO', label: 'Desayuno' },
  { id: 'ALMUERZO', label: 'Almuerzo' },
  { id: 'CENA', label: 'Cena' },
  { id: 'SNACK', label: 'Snack' },
]
const momentLabel = { DESAYUNO: 'desayuno', ALMUERZO: 'almuerzo', CENA: 'cena', SNACK: 'snack' }

/** Lista de alergias y preferencias, e ideas de comida que la respetan. */
export default function NutritionPreferences({ exclusions, loading, loadError, onChange, onExpired }) {
  const [name, setName] = useState('')
  const [type, setType] = useState('ALERGIA')
  const [saving, setSaving] = useState(false)
  const [removing, setRemoving] = useState(null)
  const [formError, setFormError] = useState('')
  const [moment, setMoment] = useState('')
  const [ideas, setIdeas] = useState(null)
  const [thinking, setThinking] = useState(false)
  const [ideasError, setIdeasError] = useState('')

  const allergies = exclusions.filter(item => item.tipo === 'ALERGIA')
  const preferences = exclusions.filter(item => item.tipo !== 'ALERGIA')

  async function add(event) {
    event.preventDefault()
    const value = name.trim()
    if (value.length < 2) { setFormError('Escribe al menos 2 caracteres.'); return }
    setSaving(true); setFormError('')
    try {
      const created = await addExclusion(value, type)
      onChange([...exclusions, created])
      setName('')
      setIdeas(null)
    } catch (err) {
      if (err.status === 401) onExpired()
      else setFormError(err.message)
    } finally { setSaving(false) }
  }

  async function remove(item) {
    setRemoving(item.idExclusion); setFormError('')
    try {
      await removeExclusion(item.idExclusion)
      onChange(exclusions.filter(entry => entry.idExclusion !== item.idExclusion))
      setIdeas(null)
    } catch (err) {
      if (err.status === 401) onExpired()
      else setFormError(err.message)
    } finally { setRemoving(null) }
  }

  async function suggest() {
    setThinking(true); setIdeasError('')
    try {
      setIdeas(await suggestMeals(moment))
    } catch (err) {
      if (err.status === 401) onExpired()
      else setIdeasError(err.message)
    } finally { setThinking(false) }
  }

  const chip = item => <li key={item.idExclusion} className={item.tipo === 'ALERGIA' ? 'is-allergy' : 'is-pref'}>
    <span>{item.nombre}</span>
    <button type="button" aria-label={`Quitar ${item.nombre}`} disabled={removing === item.idExclusion}
      onClick={() => remove(item)}><Icon name="close" /></button>
  </li>

  return <div className="np-grid">
    <section className="client-card np-card" aria-labelledby="np-list-title">
      <div className="np-head">
        <h2 id="np-list-title">Alergias y preferencias</h2>
        <span className="np-count">{exclusions.length}</span>
      </div>
      <p className="np-muted">La IA y las sugerencias nunca te propondrán estos alimentos.</p>

      <form className="np-form" onSubmit={add}>
        <label htmlFor="np-name" className="sr-only">Alimento o ingrediente</label>
        <input id="np-name" value={name} maxLength={80} disabled={saving} placeholder="Ej.: maní, mariscos, lactosa…"
          onChange={event => { setName(event.target.value); setFormError('') }} />
        <div className="np-type" role="radiogroup" aria-label="Tipo">
          {[['ALERGIA', 'Alergia'], ['PREFERENCIA', 'No me gusta']].map(([id, label]) =>
            <button type="button" key={id} role="radio" aria-checked={type === id} disabled={saving}
              className={type === id ? `is-on ${id === 'ALERGIA' ? 'allergy' : 'pref'}` : ''}
              onClick={() => setType(id)}>{label}</button>)}
        </div>
        <button type="submit" className="np-add" disabled={saving || !name.trim()}><Icon name="plus" /> Agregar</button>
      </form>
      {formError && <p className="np-error" role="alert">{formError}</p>}

      {loading ? <p className="np-muted" role="status">Cargando tu lista…</p>
        : loadError ? <p className="np-error" role="alert">{loadError}</p>
          : !exclusions.length ? <p className="np-empty"><Icon name="shield" /> Aún no agregaste alimentos. Si tienes alguna alergia, regístrala aquí.</p>
            : <>
              {allergies.length > 0 && <><h3 className="np-sub">Alergias</h3><ul className="np-chips">{allergies.map(chip)}</ul></>}
              {preferences.length > 0 && <><h3 className="np-sub">No consumo</h3><ul className="np-chips">{preferences.map(chip)}</ul></>}
            </>}
    </section>

    <section className="client-card np-card np-ideas" aria-labelledby="np-ideas-title">
      <div className="np-head">
        <h2 id="np-ideas-title">¿Qué como?</h2>
        <span className="np-badge"><Icon name="sparkles" /> IA</span>
      </div>
      <p className="np-muted">Ideas según lo que te falta hoy y tu objetivo, sin los alimentos de tu lista.</p>
      <div className="np-moments" role="radiogroup" aria-label="Momento del día">
        {moments.map(item => <button type="button" key={item.label} role="radio" aria-checked={moment === item.id}
          className={moment === item.id ? 'is-on' : ''} disabled={thinking} onClick={() => setMoment(item.id)}>{item.label}</button>)}
      </div>
      <button type="button" className="np-suggest" onClick={suggest} disabled={thinking}>
        <Icon name="sparkles" /> {thinking ? 'Pensando ideas…' : ideas ? 'Otras ideas' : 'Sugerir comidas'}
      </button>
      {ideasError && <p className="np-error" role="alert">{ideasError}</p>}

      {ideas && <div className="np-results" aria-live="polite">
        <p className="np-meta">
          {ideas.fuente === 'IA' ? 'Propuesta de la IA' : 'Del catálogo del gimnasio'} · {momentLabel[ideas.momento] || 'comida'}
          {ideas.kcalRestantes > 0 && ` · te faltan ${ideas.kcalRestantes} kcal y ${ideas.proteinaRestanteG} g de proteína`}
        </p>
        {!ideas.opciones.length ? <p className="np-empty">{ideas.mensaje}</p> : ideas.opciones.map((option, index) =>
          <article className="np-option" key={index}>
            <div className="np-option-head">
              <h3>{option.titulo}</h3>
              {option.kcalAprox && <span>≈ {option.kcalAprox} kcal</span>}
            </div>
            {option.descripcion && <p>{option.descripcion}</p>}
            {option.alimentos?.length > 0 && <ul className="np-foods">{option.alimentos.map(food => <li key={food}>{food}</li>)}</ul>}
          </article>)}
        <button type="button" className="np-ask" onClick={() => openAssistant(
          `Dame más ideas de ${momentLabel[ideas.momento] || 'comida'} que respeten mi lista de alergias y preferencias.`)}>
          <Icon name="arrow" /> Seguir con el coach
        </button>
      </div>}
    </section>
  </div>
}
