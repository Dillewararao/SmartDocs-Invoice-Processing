
import { useEffect, useState } from 'react';
import { getAllInvoices } from '../services/invoiceService';

function Dashboard() {
  const [invoices, setInvoices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchInvoices = async () => {
      try {
        const data = await getAllInvoices();
        setInvoices(data);
      } catch (err) {
        setError(err.message);
      } finally {
        setLoading(false);
      }
    };

    fetchInvoices();
  }, []);

  const totalInvoices = invoices.length;

  const humanReview = invoices.filter(
    invoice => invoice.reviewStatus === 'HUMAN_REVIEW'
  ).length;

  const processed = invoices.filter(
    invoice => invoice.reviewStatus !== 'HUMAN_REVIEW'
  ).length;

  const duplicates = invoices.filter(
    invoice => invoice.reviewReason?.toLowerCase().includes('duplicate')
  ).length;

  const stats = [
    {
      title: 'Total Invoices',
      value: totalInvoices,
      description: 'All uploaded invoices',
      icon: '📄'
    },
    {
      title: 'Processed',
      value: processed,
      description: 'Successfully processed',
      icon: '✅'
    },
    {
      title: 'Human Review',
      value: humanReview,
      description: 'Awaiting manual review',
      icon: '🔍'
    },
    {
      title: 'Duplicates',
      value: duplicates,
      description: 'Potential duplicate invoices',
      icon: '📋'
    }
  ];

  if (loading) {
    return <p>Loading dashboard...</p>;
  }

  if (error) {
    return <p>Error: {error}</p>;
  }

  return (
    <div className="dashboard">
      <div className="dashboard-heading">
        <h1>Dashboard Overview</h1>
        <p>Here's an overview of your invoice processing activity.</p>
      </div>

      <div className="stats-grid">
        {stats.map((stat) => (
          <div className="stat-card" key={stat.title}>
            <div className="stat-top">
              <h3>{stat.title}</h3>
              <span className="stat-icon">{stat.icon}</span>
            </div>

            <h2>{stat.value}</h2>
            <p>{stat.description}</p>
          </div>
        ))}
      </div>
    </div>
  );
}

export default Dashboard;
