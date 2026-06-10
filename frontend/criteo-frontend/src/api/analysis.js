import axios from 'axios'

const client = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  timeout: 10000
})

export async function fetchAnalyses() {
  const response = await client.get('/analyses')
  return response.data.data
}

export async function fetchProfileSummary() {
  const response = await client.get('/profile/summary')
  return response.data.data
}

export async function fetchMissingStats() {
  const response = await client.get('/profile/missing')
  return response.data.data
}

export async function fetchCategoryCardinality() {
  const response = await client.get('/profile/cardinality')
  return response.data.data
}

export async function fetchNumericFeatureBins(feature) {
  const response = await client.get(`/numeric-features/${feature}/bins`)
  return response.data.data
}

export async function fetchCategoricalFeatureTopValues(feature) {
  const response = await client.get(`/categorical-features/${feature}/top-values`)
  return response.data.data
}

export async function fetchFeatureCombinations() {
  const response = await client.get('/feature-combinations')
  return response.data.data
}

export async function fetchAnomalyPatterns() {
  const response = await client.get('/anomaly-patterns')
  return response.data.data
}

export async function fetchModelMetrics() {
  const response = await client.get('/model/metrics')
  return response.data.data
}

export async function fetchModelPredictions() {
  const response = await client.get('/model/predictions')
  return response.data.data
}
