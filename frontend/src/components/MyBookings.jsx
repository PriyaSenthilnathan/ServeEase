
import React, { useEffect, useState } from 'react';
import API from '../services/api';

function MyBookings() {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [cancellingId, setCancellingId] = useState(null);

  const fetchBookings = async () => {
    setLoading(true);
    setError('');

    try {
      const response = await API.get('/bookings/my');
      setBookings(response.data);
    } catch (err) {
      console.error(err);
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        'Unable to load your bookings.'
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchBookings();
  }, []);

  const handleCancel = async (bookingId) => {
    const confirmed = window.confirm(
      'Are you sure you want to cancel this booking?'
    );

    if (!confirmed) return;

    setCancellingId(bookingId);
    setError('');
    setMessage('');

    try {
      await API.put(`/bookings/${bookingId}/cancel`);
      setMessage('Booking cancelled successfully.');
      await fetchBookings();
    } catch (err) {
      console.error(err);
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        'Unable to cancel this booking.'
      );
    } finally {
      setCancellingId(null);
    }
  };

  const formatDate = (date) => {
  if (!date) return 'Not specified';

  try {
    let dateValue;

    if (Array.isArray(date)) {
      dateValue = new Date(date[0], date[1] - 1, date[2]);
    } else {
      const datePart = String(date).split('T')[0];
      const [year, month, day] = datePart.split('-').map(Number);

      if (!year || !month || !day) return 'Invalid date';

      dateValue = new Date(year, month - 1, day);
    }

    return dateValue.toLocaleDateString('en-IN', {
      day: 'numeric',
      month: 'short',
      year: 'numeric'
    });
  } catch {
    return 'Invalid date';
  }
};

  return (
    <section className="my-bookings-section">
      <div className="my-bookings-heading">
        <div>
          <h2>My Bookings</h2>
          <p>View and manage your service bookings.</p>
        </div>

        <button
          className="refresh-bookings-btn"
          onClick={fetchBookings}
          disabled={loading}
        >
          {loading ? 'Loading...' : 'Refresh'}
        </button>
      </div>

      {message && <p className="booking-message">{message}</p>}
      {error && <p className="booking-error">{error}</p>}

      {loading ? (
        <p className="bookings-empty">Loading your bookings...</p>
      ) : bookings.length === 0 ? (
        <div className="bookings-empty">
          <h3>No bookings yet</h3>
          <p>Your service bookings will appear here.</p>
        </div>
      ) : (
        <div className="my-bookings-list">
          {bookings.map((booking) => (
            <div className="my-booking-card" key={booking.id}>
              <div className="my-booking-details">
                <h3>{booking.serviceName}</h3>

                <p>
                  <strong>Provider:</strong> {booking.providerName}
                </p>

                <p>
                  <strong>Date:</strong> {formatDate(booking.bookingDate)}
                </p>

                <p>
                  <strong>Time:</strong> {booking.startTime} - {booking.endTime}
                </p>

                <span
                  className={`booking-status ${booking.status?.toLowerCase()}`}
                >
                  {booking.status}
                </span>
              </div>

              {booking.status === 'CONFIRMED' && (
                <button
                  className="cancel-booking-btn"
                  onClick={() => handleCancel(booking.id)}
                  disabled={cancellingId === booking.id}
                >
                  {cancellingId === booking.id
                    ? 'Cancelling...'
                    : 'Cancel Booking'}
                </button>
              )}
            </div>
          ))}
        </div>
      )}
    </section>
  );
}

export default MyBookings;
