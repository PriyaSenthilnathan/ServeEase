
import React, { useEffect, useState } from 'react';
import API from '../services/api';
import { useAuth } from '../context/AuthContext';
import Booking from './Booking';

function Providers({
  selectedCategoryId,
  searchTerm,
  hasActiveFilter,
  onClearFilters
}) {
  const { user } = useAuth();

  const [providers, setProviders] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedProvider, setSelectedProvider] = useState(null);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [providerResponse, categoryResponse] = await Promise.all([
          API.get('/providers'),
          API.get('/categories')
        ]);

        setProviders(providerResponse.data);
        setCategories(categoryResponse.data);
      } catch (err) {
        console.error(err);
        setError('Unable to load service providers.');
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  const getCategoryName = (categoryId) => {
    const category = categories.find(
      item => String(item.id) === String(categoryId)
    );

    return category ? category.name : 'Home Service';
  };

  const filteredProviders = providers.filter(provider => {
    const matchesCategory =
      selectedCategoryId === null ||
      String(provider.categoryId) === String(selectedCategoryId);

    const categoryName = getCategoryName(provider.categoryId);

    const searchableText = [
      provider.businessName,
      provider.description,
      provider.serviceAreas,
      categoryName
    ]
      .flat()
      .join(' ')
      .toLowerCase();

    const matchesSearch = searchableText.includes(
      searchTerm.trim().toLowerCase()
    );

    return matchesCategory && matchesSearch;
  });

  if (loading) return <p>Loading providers...</p>;
  if (error) return <p>{error}</p>;

  return (
    <>
      <section className={`providers-section ${hasActiveFilter ? 'filtered' : ''}`}>
        <div className="providers-heading">
          <div className="section-heading">
            <h2>
              {hasActiveFilter
                ? 'Matching Service Providers'
                : 'Available Service Providers'}
            </h2>

            <p>
              {hasActiveFilter
                ? `${filteredProviders.length} provider(s) found`
                : 'Find professionals for your everyday needs.'}
            </p>
          </div>

          {hasActiveFilter && (
            <button className="clear-filter-btn" onClick={onClearFilters}>
              Clear Filter
            </button>
          )}
        </div>

        {filteredProviders.length === 0 ? (
          <div className="no-providers">
            <h3>No providers found</h3>
            <p>Try another service or clear your filter.</p>
          </div>
        ) : (
          <div className="providers-grid">
            {filteredProviders.map(provider => (
              <div className="provider-card" key={provider.id}>
                <div className="provider-avatar">
                  {provider.businessName?.charAt(0).toUpperCase() || 'P'}
                </div>

                <div className="provider-details">
                  <h3>{provider.businessName}</h3>

                  <span className="provider-category">
                    {getCategoryName(provider.categoryId)}
                  </span>

                  <p>{provider.description}</p>

                  <p>
                    <strong>Experience:</strong>{' '}
                    {provider.experienceYears ?? 'Not specified'} years
                  </p>

                  <p>
                    <strong>Service Areas:</strong>{' '}
                    {Array.isArray(provider.serviceAreas)
                      ? provider.serviceAreas.join(', ')
                      : provider.serviceAreas || 'Not specified'}
                  </p>

                  {user?.role === 'USER' && (
                    <button
                      className="book-now-btn"
                      onClick={() => setSelectedProvider(provider)}
                    >
                      Book Now
                    </button>
                  )}

                  {!user && (
                    <p className="login-book-hint">
                      Login as a customer to book this service.
                    </p>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      {selectedProvider && (
        <Booking
          provider={selectedProvider}
          serviceName={getCategoryName(selectedProvider.categoryId)}
          onClose={() => setSelectedProvider(null)}
        />
      )}
    </>
  );
}

export default Providers;
