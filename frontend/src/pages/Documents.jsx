
import { useState, useEffect } from 'react'
import {
  FiUploadCloud,
  FiFileText,
  FiCheckCircle,
  FiAlertCircle,
  FiTrash2
} from 'react-icons/fi'

import {
  uploadDocument,
  getDocuments,
  deleteDocument
} from '../services/api'

function Documents() {

  const [file, setFile] = useState(null)
  const [loading, setLoading] = useState(false)
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')
  const [documents, setDocuments] = useState([])
  const [deletingId, setDeletingId] = useState(null)
  const [deleteError, setDeleteError] = useState('')
  const loadDocuments = async () => {
    try {
      const data = await getDocuments()
      setDocuments(data)
    } catch (error) {
      console.error('Unable to load documents:', error)
    }
  }

  useEffect(() => {
    loadDocuments()
  }, [])

  const handleFileChange = (event) => {
    const selectedFile = event.target.files?.[0]

    setResult(null)
    setError('')

    if (!selectedFile) {
      setFile(null)
      return
    }

    if (selectedFile.type !== 'application/pdf') {
      setError('Please select a valid PDF file.')
      setFile(null)
      return
    }

    if (selectedFile.size > 10 * 1024 * 1024) {
      setError('PDF size must not exceed 10 MB.')
      setFile(null)
      return
    }

    setFile(selectedFile)
  }

  const handleUpload = async () => {

    if (!file) {
      setError('Please select a PDF file first.')
      return
    }

    try {
      setLoading(true)
      setError('')
      setResult(null)

      const data = await uploadDocument(file)

      setResult(data)

      await loadDocuments()

      setFile(null)

      const input = document.getElementById('pdfInput')
      if (input) input.value = ''

    } catch (err) {
      setError(
        err.response?.data?.message ||
        err.response?.data ||
        err.message ||
        'Unable to upload PDF.'
      )
    } finally {
      setLoading(false)
    }
  }

  const handleDelete = async (documentId, filename) => {

  const confirmed = window.confirm(
    `Are you sure you want to delete "${filename}"?`
  )

  if (!confirmed) return

  try {
    setDeletingId(documentId)
    setDeleteError('')

    await deleteDocument(documentId)

    await loadDocuments()

  } catch (error) {
    setDeleteError(
      error.response?.data?.message ||
      error.message ||
      'Unable to delete document.'
    )
  } finally {
    setDeletingId(null)
  }
}

  return (
    <section className="dashboard-content">

      {/* Upload Section */}

      <div className="section-title">
        <h5>Upload Documents</h5>
        <p className="text-secondary small">
          Upload PDF documents to your AI knowledge base.
        </p>
      </div>

      <div className="upload-card">

        <div className="upload-icon">
          <FiUploadCloud />
        </div>

        <h5>Upload your PDF document</h5>

        <p className="text-secondary">
          Select a PDF file to extract text, generate embeddings,
          and store it in your vector database.
        </p>

        <input
          id="pdfInput"
          type="file"
          accept=".pdf,application/pdf"
          onChange={handleFileChange}
          disabled={loading}
          className="form-control upload-input"
        />

        {file && (
          <div className="selected-file">
            <FiFileText />
            <div>
              <strong>{file.name}</strong>
              <small>
                {(file.size / (1024 * 1024)).toFixed(2)} MB
              </small>
            </div>
          </div>
        )}

        <button
          className="primary-btn upload-button"
          onClick={handleUpload}
          disabled={!file || loading}
        >
          {loading ? 'Uploading and processing...' : 'Upload PDF'}
        </button>

        {loading && (
          <div className="upload-progress">
            <div className="spinner-border spinner-border-sm me-2" />
            Processing your document. Please wait...
          </div>
        )}

        {error && (
          <div className="alert alert-danger mt-3">
            <FiAlertCircle className="me-2" />
            {String(error)}
          </div>
        )}

        {result && (
          <div className="alert alert-success mt-4">
            <h6>
              <FiCheckCircle className="me-2" />
              Document uploaded successfully!
            </h6>

            <p className="mb-1">
              <strong>Filename:</strong> {result.filename}
            </p>

            <p className="mb-0">
              <strong>Chunks stored:</strong> {result.totalChunksStored}
            </p>
          </div>
        )}

      </div>

      {/* Document Library */}

      <div className="document-library">

        <div className="library-heading">
          <div>
            <h5>Uploaded Documents</h5>
            <p>Your AI knowledge base</p>
          </div>

          <span className="document-count">
            {documents.length} Documents
          </span>
        </div>

        {documents.length === 0 ? (

          <div className="empty-library">
            <FiFileText />
            <p>No documents uploaded yet.</p>
          </div>

        ) : (

          <div className="table-responsive">

            <table className="table align-middle">

              <thead>
                <tr>
                  <th>Document</th>
                  <th>Document ID</th>
                  <th>Type</th>
                  <th>Total Chunks</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>

              <tbody>

                {documents.map((doc) => (

                  <tr key={doc.documentId}>

                    <td>
                      <FiFileText className="me-2 text-primary" />
                      {doc.filename}
                    </td>

                    <td>
                      <small
                        className="text-secondary"
                        title={doc.documentId}
                      >
                        {doc.documentId}
                      </small>
                    </td>

                    <td>PDF</td>

                    <td>{doc.totalChunks}</td>

                    <td>
                      <span className="library-status">
                        Stored
                      </span>
                    </td>

                    <td>
                      <button
                        className="btn btn-outline-danger btn-sm"
                        onClick={() => handleDelete(doc.documentId, doc.filename)}
                        disabled={deletingId !== null}
                      >
                        <FiTrash2 className="me-1" />
                        {deletingId === doc.documentId ? 'Deleting...' : 'Delete'}
                      </button>
                    </td>

                  </tr>

                ))}

              </tbody>

            </table>

          </div>

        )}
        {deleteError && (
  <div className="alert alert-danger mt-3">
    {deleteError}
  </div>
)}

      </div>

    </section>
  )
}

export default Documents
