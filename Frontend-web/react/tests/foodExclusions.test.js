import { test } from 'node:test'
import assert from 'node:assert/strict'
import { matchingExclusion, mentions } from '../src/utils/foodExclusions.js'

test('reconoce tildes, mayúsculas y plurales como en Spring', () => {
  assert.equal(mentions('Mantequilla de maní', 'mani'), true)
  assert.equal(mentions('Huevo sancochado', 'huevos'), true)
  assert.equal(mentions('Mix de nueces', 'nuez'), true)
  assert.equal(mentions('Camote', 'té'), false)
})

test('prioriza las alergias sobre las preferencias', () => {
  const lista = [{ nombre: 'Leche', tipo: 'PREFERENCIA' }, { nombre: 'Lácteos', tipo: 'ALERGIA' }, { nombre: 'leche entera', tipo: 'ALERGIA' }]
  assert.equal(matchingExclusion('Leche entera', lista).tipo, 'ALERGIA')
  assert.equal(matchingExclusion('Pechuga de pollo', lista), null)
})
