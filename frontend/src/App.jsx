
import { useEffect, useState } from 'react';

import API from './services/api';
import Categories from './components/Categories';
import Providers from './components/Providers';
import { useAuth } from './context/AuthContext';
import Auth from './components/Auth';
import MyBookings from './components/MyBookings';
import ProviderAvailability from './components/ProviderAvailability';
import AdminPanel from './components/AdminPanel';
import ChatAssistant from './components/ChatAssistant';

function App() {
  const [categories, setCategories] = useState([]);
  const [providers, setProviders] = useState([]);

  const [selectedCategoryId, setSelectedCategoryId] = useState(null);
  const [searchInput, setSearchInput] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [showSuggestions, setShowSuggestions] = useState(false);

  const { user, logout, loading: authLoading } = useAuth();
  const [showAuth, setShowAuth] = useState(false);
  const [authMode, setAuthMode] = useState('login');

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [categoryResponse, providerResponse] = await Promise.all([
          API.get('/categories'),
          API.get('/providers')
        ]);

        setCategories(categoryResponse.data);
        setProviders(providerResponse.data);
      } catch (error) {
        console.error('Error loading search data:', error);
      }
    };

    fetchData();
  }, []);

  const suggestions = searchInput.trim()
    ? [
      ...categories
        .filter(category =>
          category.name.toLowerCase().includes(searchInput.trim().toLowerCase())
        )
        .map(category => ({
          type: 'category',
          id: category.id,
          name: category.name
        })),

      ...providers
        .filter(provider =>
          provider.businessName?.toLowerCase().includes(searchInput.trim().toLowerCase())
        )
        .map(provider => ({
          type: 'provider',
          id: provider.id,
          name: provider.businessName
        }))
    ].slice(0, 6)
    : [];

  const handleSuggestionClick = (suggestion) => {
    if (suggestion.type === 'category') {
      setSelectedCategoryId(suggestion.id);
      setSearchTerm('');
    } else {
      setSelectedCategoryId(null);
      setSearchTerm(suggestion.name);
    }

    setSearchInput(suggestion.name);
    setShowSuggestions(false);
  };

  const handleInputChange = (event) => {
    setSearchInput(event.target.value);
    setSearchTerm('');
    setSelectedCategoryId(null);
    setShowSuggestions(true);
  };

  const handleSearch = () => {
    setSearchTerm(searchInput.trim());
    setSelectedCategoryId(null);
    setShowSuggestions(false);
  };

  const handleCategorySelect = (categoryId) => {
    setSelectedCategoryId(categoryId);
    setSearchTerm('');

    if (categoryId === null) {
      setSearchInput('');
    } else {
      const category = categories.find(
        item => String(item.id) === String(categoryId)
      );
      setSearchInput(category?.name || '');
    }

    setShowSuggestions(false);
  };

  const clearFilters = () => {
    setSelectedCategoryId(null);
    setSearchTerm('');
    setSearchInput('');
    setShowSuggestions(false);
  };

  const hasActiveFilter =
    searchInput.trim() !== '' ||
    searchTerm !== '' ||
    selectedCategoryId !== null;

  return (
    <div className="app">
      <header className="navbar">
        <h2 className="logo">ServeEase</h2>

        <div className="nav-actions">
          {authLoading ? (
            <span>Loading...</span>
          ) : user ? (
            <>
              <span className="welcome-user">
                Welcome, {user.name}
              </span>
              <button className="login-btn" onClick={logout}>
                Logout
              </button>
            </>
          ) : (
            <>
              <button
                className="login-btn"
                onClick={() => {
                  setAuthMode('login');
                  setShowAuth(true);
                }}
              >
                Login
              </button>

              <button
                className="register-btn"
                onClick={() => {
                  setAuthMode('register');
                  setShowAuth(true);
                }}
              >
                Register
              </button>
            </>
          )}
        </div>
      </header>

      <main className="main-content">
        <section className="welcome-section">
          <h1>Find the right help for your home.</h1>
          <p>Book trusted service providers for your everyday needs.</p>

          <div className="search-container">
            <div className="search-box">
              <input
                type="text"
                placeholder="What service are you looking for?"
                value={searchInput}
                onChange={handleInputChange}
                onFocus={() => setShowSuggestions(true)}
                onKeyDown={event => {
                  if (event.key === 'Enter') {
                    handleSearch();
                  }
                  if (event.key === 'Escape') {
                    setShowSuggestions(false);
                  }
                }}
              />

              <button type="button" onClick={handleSearch}>
                Search
              </button>
            </div>

            {showSuggestions && searchInput.trim() && (
              <div className="suggestions-dropdown">
                {suggestions.length > 0 ? (
                  suggestions.map(suggestion => (
                    <div
                      className="suggestion-item"
                      key={`${suggestion.type}-${suggestion.id}`}
                      onClick={() => handleSuggestionClick(suggestion)}
                    >
                      <span className="suggestion-icon">
                        {suggestion.type === 'category' ? '⌕' : '♙'}
                      </span>

                      <div>
                        <p>{suggestion.name}</p>
                        <small>
                          {suggestion.type === 'category'
                            ? 'Service category'
                            : 'Service provider'}
                        </small>
                      </div>
                    </div>
                  ))
                ) : (
                  <p className="no-suggestions">
                    No matching services or providers found.
                  </p>
                )}
              </div>
            )}
          </div>
        </section>

        {!hasActiveFilter && (
          <Categories
            selectedCategoryId={selectedCategoryId}
            onCategorySelect={handleCategorySelect}
          />
        )}

        <Providers
          selectedCategoryId={selectedCategoryId}
          searchTerm={searchTerm}
          hasActiveFilter={hasActiveFilter}
          onClearFilters={clearFilters}
        />

        {user?.role === 'USER' && (
          <MyBookings />
        )}

        {user?.role === 'USER' && <ChatAssistant />}

        {user?.role === 'PROVIDER' && (
          <ProviderAvailability />
        )}

        {user?.role === 'ADMIN' && <AdminPanel />}

      </main>
      {showAuth && (
        <Auth
          initialMode={authMode}
          onClose={() => setShowAuth(false)}
        />
      )}
    </div>
  );
}

export default App;
