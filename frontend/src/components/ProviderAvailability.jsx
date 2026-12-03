
import React, { useEffect, useState } from 'react';
import API from '../services/api';

const days = [
  'MONDAY',
  'TUESDAY',
  'WEDNESDAY',
  'THURSDAY',
  'FRIDAY',
  'SATURDAY',
  'SUNDAY'
];

function ProviderAvailability() {
  const [schedules, setSchedules] = useState([]);
  const [dayOfWeek, setDayOfWeek] = useState('MONDAY');
  const [startTime, setStartTime] = useState('09:00');
  const [endTime, setEndTime] = useState('17:00');
  const [slotDurationMinutes, setSlotDurationMinutes] = useState(60);

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  const fetchAvailability = async () => {
    setLoading(true);
    setError('');

    try {
      const response = await API.get('/providers/availability/me');
      setSchedules(response.data);
    } catch (err) {
      console.error(err);
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        'Unable to load availability.'
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAvailability();
  }, []);

  const handleDayChange = (day) => {
    setDayOfWeek(day);
    setError('');
    setMessage('');

    const existing = schedules.find(
      schedule => schedule.dayOfWeek === day
    );

    if (existing) {
      setStartTime(existing.startTime);
      setEndTime(existing.endTime);
      setSlotDurationMinutes(existing.slotDurationMinutes);
    } else {
      setStartTime('09:00');
      setEndTime('17:00');
      setSlotDurationMinutes(60);
    }
  };

  const handleSave = async (event) => {
    event.preventDefault();

    setSaving(true);
    setError('');
    setMessage('');

    try {
      await API.put('/providers/availability', {
        dayOfWeek,
        startTime,
        endTime,
        slotDurationMinutes: Number(slotDurationMinutes)
      });

      setMessage(`Availability saved for ${dayOfWeek}.`);
      await fetchAvailability();
    } catch (err) {
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        'Unable to save availability.'
      );
    } finally {
      setSaving(false);
    }
  };

  const handleDisable = async () => {
    if (!window.confirm(`Disable availability for ${dayOfWeek}?`)) {
      return;
    }

    setError('');
    setMessage('');

    try {
      await API.delete(`/providers/availability/${dayOfWeek}`);
      setMessage(`Availability disabled for ${dayOfWeek}.`);
      await fetchAvailability();
    } catch (err) {
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        'Unable to disable availability.'
      );
    }
  };

  const selectedSchedule = schedules.find(
    schedule => schedule.dayOfWeek === dayOfWeek
  );

  return (
    <section className="availability-section">
      <div className="availability-heading">
        <h2>Manage Availability</h2>
        <p>Set your working days and available booking hours.</p>
      </div>

      {error && <p className="booking-error">{error}</p>}
      {message && <p className="booking-message">{message}</p>}

      <div className="availability-card">
        <div className="availability-days">
          {days.map(day => {
            const schedule = schedules.find(
              item => item.dayOfWeek === day
            );

            return (
              <button
                type="button"
                key={day}
                className={`availability-day ${
                  dayOfWeek === day ? 'selected' : ''
                }`}
                onClick={() => handleDayChange(day)}
              >
                <span>{day.slice(0, 3)}</span>
                <small>
                  {schedule
                    ? schedule.active ? 'Active' : 'Disabled'
                    : 'Not set'}
                </small>
              </button>
            );
          })}
        </div>

        <form className="availability-form" onSubmit={handleSave}>
          <h3>{dayOfWeek}</h3>

          {loading ? (
            <p>Loading availability...</p>
          ) : (
            <>
              <div className="availability-fields">
                <div>
                  <label>Start Time</label>
                  <input
                    type="time"
                    value={startTime}
                    onChange={e => setStartTime(e.target.value)}
                    required
                  />
                </div>

                <div>
                  <label>End Time</label>
                  <input
                    type="time"
                    value={endTime}
                    onChange={e => setEndTime(e.target.value)}
                    required
                  />
                </div>

                <div>
                  <label>Slot Duration</label>
                  <select
                    value={slotDurationMinutes}
                    onChange={e =>
                      setSlotDurationMinutes(Number(e.target.value))
                    }
                  >
                    <option value={15}>15 minutes</option>
                    <option value={30}>30 minutes</option>
                    <option value={45}>45 minutes</option>
                    <option value={60}>60 minutes</option>
                    <option value={90}>90 minutes</option>
                    <option value={120}>120 minutes</option>
                    <option value={180}>180 minutes</option>
                    <option value={240}>240 minutes</option>
                  </select>
                </div>
              </div>

              <div className="availability-actions">
                <button
                  type="submit"
                  className="availability-save-btn"
                  disabled={saving}
                >
                  {saving ? 'Saving...' : 'Save Availability'}
                </button>

                {selectedSchedule?.active && (
                  <button
                    type="button"
                    className="availability-disable-btn"
                    onClick={handleDisable}
                  >
                    Disable Day
                  </button>
                )}
              </div>
            </>
          )}
        </form>
      </div>

      <div className="weekly-schedule">
        <h3>Your Weekly Schedule</h3>

        {loading ? (
          <p>Loading schedule...</p>
        ) : schedules.length === 0 ? (
          <p>No availability configured yet.</p>
        ) : (
          days.map(day => {
            const schedule = schedules.find(
              item => item.dayOfWeek === day
            );

            if (!schedule) return null;

            return (
              <div className="schedule-row" key={day}>
                <strong>{day}</strong>
                <span>
                  {schedule.startTime} - {schedule.endTime}
                </span>
                <span>
                  {schedule.slotDurationMinutes} min slots
                </span>
                <span className={
                  schedule.active ? 'schedule-active' : 'schedule-disabled'
                }>
                  {schedule.active ? 'Active' : 'Disabled'}
                </span>
              </div>
            );
          })
        )}
      </div>
    </section>
  );
}

export default ProviderAvailability;
