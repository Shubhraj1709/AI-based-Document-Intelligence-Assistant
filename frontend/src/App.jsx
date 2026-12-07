
import { useEffect, useState } from 'react'
import { getStatistics } from './services/api'
import './App.css'
import Documents from './pages/Documents.jsx'
import Chat from './pages/Chat.jsx'

import {
  FiHome,
  FiFileText,
  FiMessageSquare,
  FiSettings,
  FiUploadCloud,
  FiDatabase,
  FiCpu,
  FiMenu
} from 'react-icons/fi'

function App() {
  const [activePage, setActivePage] = useState('Dashboard')

  const menuItems = [
    { name: 'Dashboard', icon: <FiHome /> },
    { name: 'Documents', icon: <FiFileText /> },
    { name: 'AI Chat', icon: <FiMessageSquare /> },
    { name: 'Settings', icon: <FiSettings /> }
  ]

  const [statistics, setStatistics] = useState({
  total_documents: 0,
  total_chunks: 0
})

useEffect(() => {
  const loadStatistics = async () => {
    try {
      const data = await getStatistics()
      setStatistics(data)
    } catch (error) {
      console.error('Unable to load dashboard statistics:', error)
    }
  }

  loadStatistics()
}, [])

  return (
    <div className="app-container">

      {/* Sidebar */}
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-icon">
            <FiCpu />
          </div>
          <div>
            <h5>DocuMind AI</h5>
            <small>Document Intelligence</small>
          </div>
        </div>

        <p className="menu-heading">WORKSPACE</p>

        <nav>
          {menuItems.map((item) => (
            <button
              key={item.name}
              className={`nav-item ${
                activePage === item.name ? 'active' : ''
              }`}
              onClick={() => setActivePage(item.name)}
            >
              {item.icon}
              <span>{item.name}</span>
            </button>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <div className="user-avatar">SY</div>
          <div>
            <strong>My Workspace</strong>
            <small>Local AI Assistant</small>
          </div>
        </div>
      </aside>

      {/* Main Content */}
      <main className="main-content">

        <header className="topbar">
          <div>
            <button className="mobile-menu">
              <FiMenu />
            </button>
            <h4>{activePage}</h4>
            <p>Welcome to your AI Document Intelligence Assistant.</p>
          </div>

          <div className="status">
            <span className="status-dot"></span>
            AI System Ready
          </div>
        </header>

            {activePage === 'Documents' ? (
      <Documents />
    ) : activePage === 'AI Chat' ? (
      <Chat />
    ) : (
      <section className="dashboard-content">

          <div className="welcome-card">
            <div>
              <span className="welcome-label">YOUR AI WORKSPACE</span>
              <h2>Understand your documents<br />with AI.</h2>
              <p>
                Upload PDFs, ask questions, and get intelligent
                answers backed by your documents.
              </p>
            </div>
            <div className="welcome-icon">
              <FiCpu />
            </div>
          </div>

          <div className="section-title">
            <h5>System Overview</h5>
          </div>

          <div className="row g-3 mb-4">

            <div className="col-md-4">
              <div className="stat-card">
                <div className="stat-icon purple">
                  <FiFileText />
                </div>
                <p>Documents Uploaded</p>
                <h3>{statistics.total_documents}</h3>
                <small>Your document library</small>
              </div>
            </div>

            <div className="col-md-4">
              <div className="stat-card">
                <div className="stat-icon blue">
                  <FiDatabase />
                </div>
                <p>Vector Database</p>
                <h3>{statistics.total_chunks} Chunks</h3>
                <small>PostgreSQL + pgvector</small>
              </div>
            </div>

            <div className="col-md-4">
              <div className="stat-card">
                <div className="stat-icon green">
                  <FiCpu />
                </div>
                <p>AI Model</p>
                <h3>Ollama</h3>
                <small>Llama 3.2</small>
              </div>
            </div>

          </div>

          <div className="section-title">
            <h5>Get Started</h5>
          </div>

          <div className="row g-3">

            <div className="col-md-6">
              <div className="action-card">
                <div className="action-icon">
                  <FiUploadCloud />
                </div>
                <h5>Upload Documents</h5>
                <p>
                  Upload PDF files and store their embeddings
                  in your vector database.
                </p>
                <button
                  className="primary-btn"
                  onClick={() => setActivePage('Documents')}
                >
                  Upload PDF
                </button>
              </div>
            </div>

            <div className="col-md-6">
              <div className="action-card">
                <div className="action-icon chat-icon">
                  <FiMessageSquare />
                </div>
                <h5>Chat with Documents</h5>
                <p>
                  Ask questions and receive answers based
                  on your uploaded documents.
                </p>
                <button
                  className="primary-btn"
                  onClick={() => setActivePage('AI Chat')}
                >
                  Start Chatting
                </button>
              </div>
            </div>

          </div>

          <footer>
            AI Document Intelligence Assistant · Built with
            Java, Spring AI, React and Ollama
          </footer>

        </section>
)}
      </main>
    </div>
  )
}

export default App