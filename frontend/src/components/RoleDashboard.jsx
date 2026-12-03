
import React from 'react';

function RoleDashboard({ user }) {
  if (!user) return null;

  return (
    <section className="role-dashboard">
      {user.role === 'USER' && (
        <>
          <h2>Customer Dashboard</h2>
          <p>Find trusted service providers and manage your bookings.</p>
        </>
      )}

      {user.role === 'PROVIDER' && (
        <>
          <h2>Provider Dashboard</h2>
          <p>Manage your services, availability, and customer bookings.</p>
        </>
      )}

      {user.role === 'ADMIN' && (
        <>
          <h2>Admin Dashboard</h2>
          <p>Manage users, providers, categories, bookings, and documents.</p>
        </>
      )}
    </section>
  );
}

export default RoleDashboard;
