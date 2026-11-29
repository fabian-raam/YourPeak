// Misma comparación que Spring: sin tildes ni mayúsculas y tolerando el plural simple.
const normalize = value => String(value ?? '').normalize('NFD').replace(/\p{M}+/gu, '').toLowerCase()
const words = value => normalize(value).replace(/[^a-z0-9]+/g, ' ').trim()

export function mentions(text, exclusion) {
  const haystack = ` ${words(text)} `
  const term = words(exclusion)
  if (!term) return false
  const root = term.endsWith('ces') ? `${term.slice(0, -3)}z`
    : term.endsWith('es') && term.length > 4 ? term.slice(0, -2)
      : term.endsWith('s') && term.length > 3 ? term.slice(0, -1) : term
  return haystack.includes(` ${term}`) || haystack.includes(` ${root}`)
    || (root.endsWith('z') && haystack.includes(` ${root.slice(0, -1)}ces`))
}

/** Primera exclusión que coincide con el nombre del alimento (las alergias primero). */
export function matchingExclusion(foodName, exclusions) {
  const ordered = [...exclusions].sort((a, b) => (a.tipo === 'ALERGIA' ? 0 : 1) - (b.tipo === 'ALERGIA' ? 0 : 1))
  return ordered.find(item => mentions(foodName, item.nombre)) || null
}
