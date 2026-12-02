import { useState } from 'react';

function PrijavaAdmin({ onPrijava, onPreklici }) {
  const [uporabnisko, setUporabnisko] = useState('');
  const [geslo, setGeslo] = useState('');
  const [napaka, setNapaka] = useState('');

  const prijavi = (e) => {
    e.preventDefault();
    if (uporabnisko === 'admin' && geslo === 'admin') {
      setNapaka('');
      onPrijava();
    } else {
      setNapaka('Napačno uporabniško ime ali geslo.');
    }
  };

  return (
    <div style={{ border: '1px solid #ccc', borderRadius: 6, padding: 12, marginBottom: 12, maxWidth: 300 }}>
      <strong>Prijava administratorja</strong>
      <form onSubmit={prijavi} style={{ marginTop: 8 }}>
        <div style={{ marginBottom: 6 }}>
          <input
            placeholder="Uporabniško ime"
            value={uporabnisko}
            onChange={e => setUporabnisko(e.target.value)}
            autoFocus
          />
        </div>
        <div style={{ marginBottom: 6 }}>
          <input
            type="password"
            placeholder="Geslo"
            value={geslo}
            onChange={e => setGeslo(e.target.value)}
          />
        </div>
        {napaka && <p style={{ color: 'red', margin: '4px 0' }}>{napaka}</p>}
        <button type="submit">Prijava</button>
        <button type="button" onClick={onPreklici} style={{ marginLeft: 4 }}>Prekliči</button>
      </form>
    </div>
  );
}

export default PrijavaAdmin;