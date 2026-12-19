\# SmartDocs – Invoice Processing System



SmartDocs is a full-stack invoice processing application built using \*\*Java Spring Boot and React\*\*. It allows users to upload invoices, extract invoice information from PDF and image files, detect potential duplicate invoices, and identify invoices that require human review.



\## Features



\- Upload invoices in PDF, PNG, JPG, and JPEG formats.

\- Extract invoice information from documents.

\- Support text-based PDFs and scanned documents using OCR.

\- Automatically identify and manage vendors.

\- Detect potential duplicate invoices using vendor name and normalized invoice number.

\- Flag duplicate or invalid invoices for human review.

\- View all invoices and their details.

\- Dashboard displaying invoice statistics.

\- REST API integration between React and Spring Boot.



\## Technology Stack



\### Backend

\- Java 17

\- Spring Boot

\- Spring Data JPA

\- Hibernate

\- MySQL

\- Apache PDFBox

\- Tess4J / Tesseract OCR

\- Maven



\### Frontend

\- React

\- JavaScript

\- HTML

\- CSS

\- Vite



\### Tools

\- IntelliJ IDEA

\- Visual Studio Code

\- Postman

\- Git and GitHub



\## Project Structure



```text

SmartDocs-Invoice-Processing/

│

├── frontend/

│   ├── src/

│   │   ├── pages/

│   │   ├── services/

│   │   ├── App.jsx

│   │   ├── App.css

│   │   └── index.css

│   ├── package.json

│   └── vite.config.js

│

├── invoice-processing/

│   ├── src/

│   │   ├── main/

│   │   │   └── java/

│   │   └── test/

│   ├── pom.xml

│   └── mvnw

│

├── .gitignore

└── README.md

```



\## Application Setup



\### 1. Clone the Repository



```bash

git clone https://github.com/Dillewararao/SmartDocs-Invoice-Processing.git

```



\### 2. Backend Setup



Open the backend folder:



```bash

cd invoice-processing/invoice-processing

```



Configure your MySQL database and create the required `application.properties` file with your local database credentials.



Start the Spring Boot application:



```bash

mvn spring-boot:run

```



Backend runs at:



`http://localhost:8080`



\### 3. Frontend Setup



Open another terminal:



```bash

cd frontend

```



Install dependencies:



```bash

npm install

```



Start the React application:



```bash

npm run dev

```



Frontend runs at:



`http://localhost:5173`



\## API Endpoints



| Method | Endpoint | Description |

|---|---|---|

| GET | `/api/invoices` | Get all invoices |

| GET | `/api/invoices/{id}` | Get invoice by ID |

| GET | `/api/invoices/vendor/{vendorId}` | Get invoices by vendor |

| GET | `/api/invoices/review` | Get invoices requiring review |

| POST | `/api/invoices/upload` | Upload an invoice |



\## Duplicate Detection



SmartDocs checks invoices using the vendor and normalized invoice number.



When a potential duplicate is detected, the invoice is saved and flagged for human review instead of being automatically processed.



\## Author



\*\*Dangeti Dilleswara Rao\*\*



GitHub: https://github.com/Dillewararao



\---



\*SmartDocs – Making invoice processing smarter and more reliable.\*



\*SmartDocs – Making invoice processing smarter and more reliable.\*



\## Application Screenshots



\### 1. Dashboard



!\[SmartDocs Dashboard](screenshots/dashboard.png)



\### 2. Upload Invoice



!\[Upload Invoice](screenshots/upload.png)



\### 3. All Invoices



!\[All Invoices](screenshots/invoices.png)



\### 4. Human Review



!\[Human Review](screenshots/humanreview.png)

