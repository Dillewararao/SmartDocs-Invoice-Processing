
import { useState } from 'react';
import Dashboard from './pages/Dashboard';
import UploadInvoice from './pages/UploadInvoice';
import InvoiceList from './pages/InvoiceList';
import HumanReview from './pages/HumanReview';
import InvoiceDetails from './pages/InvoiceDetails';
import './App.css';

function App() {
  const [activePage, setActivePage] = useState('Dashboard');
  const [selectedInvoiceId, setSelectedInvoiceId] = useState(null);
  const menuItems = [
    'Dashboard',
    'Upload Invoice',
    'All Invoices',
    'Human Review'
  ];

  return (
    <div className="app-container">

      {/* Sidebar */}
      <aside className="sidebar">
        <h2 className="logo">SmartDocs</h2>

        <nav>
          {menuItems.map((item) => (
            <a
              key={item}
              href="#"
              className={`nav-link ${
                activePage === item ? 'active' : ''
              }`}
              onClick={(event) => {
                event.preventDefault();
                setActivePage(item);
              }}
            >
              {item}
            </a>
          ))}
        </nav>
      </aside>

      {/* Main Content */}
      <main className="main-content">
        <header className="header">
          <h2>{activePage}</h2>
          <span>SmartDocs Invoice Processing</span>
        </header>

        <section className="dashboard-content">
          {activePage === 'Dashboard' ? (
            <Dashboard />
          ) : activePage === 'Upload Invoice' ? (
            <UploadInvoice />
          ) : activePage === 'All Invoices' ? (
            <InvoiceList
              onViewInvoice={(id) => {
                setSelectedInvoiceId(id);
                setActivePage('Invoice Details');
              }}
            />
          ) : activePage === 'Human Review' ? (
            <HumanReview />
          ) : activePage === 'Invoice Details' ? (
            <InvoiceDetails invoiceId={selectedInvoiceId} />
          ) : null}
        </section>

      </main>

    </div>
  );
}

export default App;
