
import { useState } from 'react'
import {
  FiSend,
  FiMessageSquare,
  FiFileText,
  FiCpu,
  FiUser,
  FiX
} from 'react-icons/fi'

import { askQuestion } from '../services/api'

function Chat() {

  const [question, setQuestion] = useState('')
  const [messages, setMessages] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [selectedSource, setSelectedSource] = useState(null)
  const handleSend = async (event) => {
    event.preventDefault()

    const currentQuestion = question.trim()

    if (!currentQuestion || loading) return

    setQuestion('')
    setError('')

    const userMessage = {
      id: Date.now(),
      role: 'user',
      content: currentQuestion
    }

    setMessages(prev => [...prev, userMessage])
    setLoading(true)

    try {
      const data = await askQuestion(currentQuestion)

      const aiMessage = {
        id: Date.now() + 1,
        role: 'assistant',
        content: data.answer,
        sources: data.sources || []
      }

      setMessages(prev => [...prev, aiMessage])

    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to get an answer. Please check your backend.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <>
    <section className="chat-page">

      <div className="chat-header">
        <div>
          <h5>Chat with Documents</h5>
          <p>Ask questions about your uploaded PDF documents.</p>
        </div>

        <div className="chat-model-status">
          <span></span>
          Llama 3.2
        </div>
      </div>

      <div className="chat-container">

        <div className="chat-messages">

          {messages.length === 0 && (
            <div className="chat-welcome">

              <div className="chat-welcome-icon">
                <FiCpu />
              </div>

              <h4>How can I help you?</h4>

              <p>
                Ask questions about your uploaded documents.
                I'll retrieve relevant information and generate answers.
              </p>

              <div className="suggestion-list">
                <button onClick={() =>
                  setQuestion('Explain Spring Component Scanning.')
                }>
                  Explain Spring Component Scanning
                </button>

                <button onClick={() =>
                  setQuestion('What is the purpose of @Autowired?')
                }>
                  What is @Autowired?
                </button>

                <button onClick={() =>
                  setQuestion('Explain Spring Boot annotations.')
                }>
                  Explain Spring Boot annotations
                </button>
              </div>

            </div>
          )}

          {messages.map((message) => (

            <div
              key={message.id}
              className={`message-row ${message.role}`}
            >

              <div className="message-avatar">
                {message.role === 'user'
                  ? <FiUser />
                  : <FiCpu />
                }
              </div>

              <div className="message-content">

                <strong>
                  {message.role === 'user' ? 'You' : 'AI Assistant'}
                </strong>

                <div className="message-text">
                  {message.content}
                </div>

                {message.sources?.length > 0 && (
                    <div className="source-section">
                      <h6>
                        <FiFileText /> Sources ({message.sources.length})
                      </h6>

                      {message.sources.map((source) => (
                        <button
                          type="button"
                          className="source-card source-card-clickable"
                          key={source.sourceId}
                          onClick={() => setSelectedSource(source)}
                        >
                          <div>
                            <strong>{source.sourceId}</strong>
                            <span>{source.filename}</span>
                          </div>

                          <small>Chunk: {source.chunkIndex}</small>
                          <small>View source →</small>
                        </button>
                      ))}
                    </div>
                  )}

              </div>

            </div>

          ))}   

          {loading && (
            <div className="message-row assistant">
              <div className="message-avatar">
                <FiCpu />
              </div>

              <div className="message-content">
                <strong>AI Assistant</strong>
                <div className="loading-message">
                  <span></span>
                  <span></span>
                  <span></span>
                  Thinking...
                </div>
              </div>
            </div>
          )}

          {error && (
            <div className="alert alert-danger">
              {error}
            </div>
          )}

        </div>

        <form className="chat-input-area" onSubmit={handleSend}>

          <input
            type="text"
            value={question}
            onChange={(e) => setQuestion(e.target.value)}
            placeholder="Ask something about your documents..."
            disabled={loading}
          />

          <button
            type="submit"
            disabled={!question.trim() || loading}
            title="Send message"
          >
            <FiSend />
          </button>

        </form>

        <p className="chat-disclaimer">
          AI-generated responses may contain errors.
          Verify important information against your documents.
        </p>

      </div>

    </section>

    {/* Source Details Modal */}
    {selectedSource && (
      <div
        className="source-modal-overlay"
        onClick={() => setSelectedSource(null)}
      >
        <div
          className="source-modal"
          onClick={(e) => e.stopPropagation()}
        >
          <div className="source-modal-header">
            <div>
              <h5>Source Details</h5>
              <p>{selectedSource.filename}</p>
            </div>

            <button
              type="button"
              onClick={() => setSelectedSource(null)}
            >
              <FiX />
            </button>
          </div>

          <div className="source-modal-details">
            <p><strong>Source ID:</strong> {selectedSource.sourceId}</p>
            <p><strong>Document ID:</strong> {selectedSource.documentId}</p>
            <p><strong>Chunk Index:</strong> {selectedSource.chunkIndex}</p>
          </div>

          <div className="source-modal-content">
            <h6>Retrieved Document Content</h6>
            <pre>{selectedSource.content}</pre>
          </div>
        </div>
      </div>
    )}
  </>
)
}

export default Chat
