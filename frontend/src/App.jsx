import { useEffect, useState } from 'react';

function App() {
  const [status, setStatus] = useState('Connecting to backend...');

  useEffect(() => {
    fetch('http://localhost:8080/api/hello')
      .then((response) => response.json())
      .then((data) => setStatus(data.message))
      .catch((error) => {
        console.error(error);
        setStatus('Failed to connect to backend.');
      });
  }, []);

  return (
    <div style={{ padding: '2rem', fontFamily: 'sans-serif' }}>
      <h1>Social Media Blogging Platform</h1>
      <p><strong>Server Status:</strong> {status}</p>
    </div>
  );
}

export default App;