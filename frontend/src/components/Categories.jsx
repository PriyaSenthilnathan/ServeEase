import React, { useEffect, useState } from 'react';
import API from '../services/api';

import plumbing from '../assets/images/plumbing.jpg';
import electrical from '../assets/images/electrical.jpg';
import painting from '../assets/images/painting.jpg';
import cleaning from '../assets/images/cleaning.jpg';
import acRepair from '../assets/images/ac-repair.jpg';
import applianceRepair from '../assets/images/appliance-repair.jpg';

const categoryImages = {
  plumbing,
  electrical,
  painting,
  cleaning,
  'ac repair': acRepair,
  'appliance repair': applianceRepair
};

function Categories({ selectedCategoryId, onCategorySelect }) {
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchCategories = async () => {
      try {
        const response = await API.get('/categories');
        setCategories(response.data);
      } catch (err) {
        console.error(err);
        setError('Unable to load services.');
      } finally {
        setLoading(false);
      }
    };

    fetchCategories();
  }, []);

  if (loading) return <p>Loading services...</p>;
  if (error) return <p>{error}</p>;

  return (
    <section className="categories-section">
      <div className="section-heading">
        <h2>Popular Services</h2>
        <p>Explore services for your home.</p>
      </div>

      <div className="categories-grid">
        {categories.map((category) => {
          const image = categoryImages[category.name.toLowerCase()];

          return (
            <div
              className={`category-card ${
                String(selectedCategoryId) === String(category.id)
                  ? 'selected'
                  : ''
              }`}
              key={category.id}
              onClick={() => onCategorySelect(category.id)}
            >
              {image && (
                <img src={image} alt={category.name} />
              )}

              <h3>{category.name}</h3>
            </div>
          );
        })}
      </div>

      {selectedCategoryId !== null && (
        <button
          className="clear-filter-btn"
          onClick={() => onCategorySelect(null)}
        >
          Show All Services
        </button>
      )}
    </section>
  );
}

export default Categories;
