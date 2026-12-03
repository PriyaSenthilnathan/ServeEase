
import React, { useState } from 'react';
import API from '../services/api';

function ChatAssistant() {
    const [question, setQuestion] = useState('');
    const [messages, setMessages] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();

        const userQuestion = question.trim();

        if (!userQuestion || loading) return;

        if (userQuestion.length > 1000) {
            setError('Question cannot exceed 1000 characters.');
            return;
        }

        setMessages(prev => [
            ...prev,
            { role: 'user', content: userQuestion }
        ]);

        setQuestion('');
        setLoading(true);
        setError('');

        try {
            const response = await API.post('/rag/chat', {
                question: userQuestion
            });

            setMessages(prev => [
                ...prev,
                {
                    role: 'assistant',
                    content: response.data.answer,
                    sources: response.data.sources || []
                }
            ]);
        } catch (err) {
            console.error('Chat error:', err);

            setError(
                err.response?.data?.message ||
                'Unable to get a response. Please try again.'
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <section className="chat-assistant-section">
            <div className="section-heading">
                <h2>ServeEase AI Assistant</h2>
                <p>Ask questions about our service information and policies.</p>
            </div>

            <div className="chat-container">
                <div className="chat-messages">
                    {messages.length === 0 && (
                        <div className="chat-empty">
                            <h3>How can I help you?</h3>
                            <p>Ask a question based on the uploaded knowledge documents.</p>
                        </div>
                    )}

                    {messages.map((message, index) => (
                        <div
                            key={index}
                            className={`chat-message ${message.role}`}
                        >
                            <strong>
                                {message.role === 'user' ? 'You' : 'AI Assistant'}
                            </strong>

                            <p>{message.content}</p>

                            {message.sources?.length > 0 && (
                                <div className="chat-sources">
                                    <strong>Sources:</strong>

                                    {message.sources.map((source, sourceIndex) => (
                                        <p key={sourceIndex}>
                                            {source.fileName}
                                            {source.chunkIndex !== undefined &&
                                                ` (Chunk ${source.chunkIndex})`}
                                        </p>
                                    ))}
                                </div>
                            )}
                        </div>
                    ))}

                    {loading && (
                        <div className="chat-loading">
                            AI is preparing your answer...
                        </div>
                    )}
                </div>

                {error && (
                    <p className="error-message">{error}</p>
                )}

                <form className="chat-input-form" onSubmit={handleSubmit}>
                    <input
                        type="text"
                        value={question}
                        onChange={(e) => setQuestion(e.target.value)}
                        placeholder="Ask your question..."
                        maxLength={1000}
                        disabled={loading}
                    />

                    <button type="submit" disabled={loading || !question.trim()}>
                        {loading ? 'Sending...' : 'Send'}
                    </button>
                </form>
            </div>
        </section>
    );
}

export default ChatAssistant;
