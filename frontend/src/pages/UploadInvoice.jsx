
import { useState } from 'react';
import { uploadInvoice } from '../services/invoiceService';

function UploadInvoice() {
  const [selectedFile, setSelectedFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [successMessage, setSuccessMessage] = useState('');
  const [errorMessage, setErrorMessage] = useState('');

  const handleFileChange = (event) => {
    const file = event.target.files[0];

    setSelectedFile(file || null);
    setSuccessMessage('');
    setErrorMessage('');
  };

  const handleUpload = async (event) => {
    event.preventDefault();

    if (!selectedFile) {
      setErrorMessage('Please select an invoice file.');
      return;
    }

    try {
      setUploading(true);
      setErrorMessage('');
      setSuccessMessage('');

      const savedInvoice = await uploadInvoice(selectedFile);

      setSuccessMessage(
        `Invoice ${savedInvoice.invoiceNumber || ''} uploaded successfully!`
      );

      setSelectedFile(null);
      event.target.reset();

    } catch (error) {
      setErrorMessage(error.message);
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="upload-page">

      <div className="upload-heading">
        <h1>Upload Invoice</h1>
        <p>Upload your invoice document for processing.</p>
      </div>

      <form className="upload-container" onSubmit={handleUpload}>

        <div className="upload-icon">📄</div>

        <h2>Select Invoice File</h2>

        <p>
          Choose an invoice document from your computer.
        </p>

        <input
          type="file"
          accept=".pdf,.png,.jpg,.jpeg"
          onChange={handleFileChange}
        />

        {selectedFile && (
          <p className="selected-file">
            Selected file: {selectedFile.name}
          </p>
        )}

        <button
          type="submit"
          className="upload-button"
          disabled={uploading}
        >
          {uploading ? 'Uploading...' : 'Upload Invoice'}
        </button>

        {successMessage && (
          <p className="success-message">
            {successMessage}
          </p>
        )}

        {errorMessage && (
          <p className="error-message">
            {errorMessage}
          </p>
        )}

        <p className="file-info">
          Supported formats: PDF, PNG, JPG, JPEG
        </p>

      </form>

    </div>
  );
}

export default UploadInvoice;
