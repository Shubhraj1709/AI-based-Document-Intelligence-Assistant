import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 120000
})

// Upload PDF document
export const uploadDocument = async (file) => {
  const formData = new FormData()
  formData.append('file', file)

  const response = await api.post(
    '/documents/store',
    formData
  )

  return response.data
}

// Ask a question using RAG
export const askQuestion = async (question) => {
  const response = await api.get('/rag/ask', {
    params: { question }
  })

  return response.data
}

export const getDocuments = async () => {
  const response = await api.get('/documents/library')
  return response.data
}

export const getStatistics = async () => {
  const response = await api.get('/documents/statistics')
  return response.data
}


export const deleteDocument = async (documentId) => {
  const response = await api.delete(`/documents/${documentId}`)
  return response.data
}


export default api
