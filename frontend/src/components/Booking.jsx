
import React, { useEffect, useState } from 'react';
import API from '../services/api';

function Booking({ provider, serviceName, onClose }) {
  const [bookingDate, setBookingDate] = useState('');
  const [availableSlots, setAvailableSlots] = useState([]);
  const [startTime, setStartTime] = useState('');
  const [loadingSlots, setLoadingSlots] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const today = new Date().toLocaleDateString('en-CA');

  useEffect(() => {
    if (!bookingDate) {
      setAvailableSlots([]);
      setStartTime('');
      return;
    }

    const fetchSlots = async () => {
      setLoadingSlots(true);
      setError('');
      setStartTime('');

      try {
        const response = await API.get(
          `/providers/${provider.id}/slots`,
          { params: { date: bookingDate } }
        );

        setAvailableSlots(response.data.availableSlots || []);
      } catch (err) {
        setAvailableSlots([]);
        setError(
          err.response?.data?.message ||
          'Unable to load available time slots.'
        );
      } finally {
        setLoadingSlots(false);
      }
    };

    fetchSlots();
  }, [bookingDate, provider.id]);

  const handleSubmit = async (event) => {
    event.preventDefault();

    setError('');
    setSuccess('');

    if (!bookingDate || !startTime) {
      setError('Please select a date and time slot.');
      return;
    }

    setSubmitting(true);

    try {
      await API.post('/bookings', {
        providerId: provider.id,
        serviceName,
        bookingDate,
        startTime
      });

      setSuccess('Your booking has been confirmed!');
      setBookingDate('');
      setAvailableSlots([]);
      setStartTime('');
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to create booking. Please try again.'
      );
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="booking-overlay">
      <div className="booking-card">
        <button className="booking-close" onClick={onClose}>
          ×
        </button>

        <h2>Book a Service</h2>

        <div className="booking-provider-info">
          <h3>{provider.businessName}</h3>
          <p>{serviceName}</p>
        </div>

        {success ? (
          <div className="booking-success">
            <h3>Booking Confirmed!</h3>
            <p>{success}</p>
            <button onClick={onClose}>Done</button>
          </div>
        ) : (
          <form onSubmit={handleSubmit}>
            <label>Select Booking Date</label>

            <input
              type="date"
              min={today}
              value={bookingDate}
              onChange={(e) => setBookingDate(e.target.value)}
              required
            />

            <label>Available Time Slots</label>

            {!bookingDate && (
              <p className="booking-hint">
                Select a date to view available slots.
              </p>
            )}

            {loadingSlots && (
              <p className="booking-hint">Loading available slots...</p>
            )}

            {bookingDate && !loadingSlots && availableSlots.length === 0 && (
              <p className="booking-hint">
                No available slots for this date. Try another date.
              </p>
            )}

            {availableSlots.length > 0 && (
              <div className="booking-slots">
                {availableSlots.map((slot) => {
                  const slotStart = slot.split(' - ')[0];

                  return (
                    <button
                      type="button"
                      key={slot}
                      className={
                        startTime === slotStart
                          ? 'booking-slot selected'
                          : 'booking-slot'
                      }
                      onClick={() => setStartTime(slotStart)}
                    >
                      {slot}
                    </button>
                  );
                })}
              </div>
            )}

            {error && <p className="booking-error">{error}</p>}

            <button
              type="submit"
              className="booking-submit"
              disabled={submitting || !startTime}
            >
              {submitting ? 'Booking...' : 'Confirm Booking'}
            </button>
          </form>
        )}
      </div>
    </div>
  );
}

export default Booking;
