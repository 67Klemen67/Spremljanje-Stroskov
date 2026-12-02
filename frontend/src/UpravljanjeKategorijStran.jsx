import { useState, useEffect } from 'react';

const URL = 'http://localhost:8080/kategorije';

function UpravljanjeKategorijStran() {
  const [kategorije, setKategorije] = useState([]);
  const [napaka, setNapaka] = useState('');
  const [urejana, setUrejana] = useState(null); // kategorija, ki jo preimenujemo
  const [novoIme, setNovoIme] = useState('');
  const [brisana, setBrisana] = useState(null); // kategorija, ki jo brišemo


  const nalozi = () => {
    fetch(URL)
      .then(r => r.json())
      .then(setKategorije)
      .catch(() => setNapaka('Kategorij ni bilo mogoče naložiti.'));
  };

  useEffect(() => { nalozi(); }, []);

  
  const odpriPanel = (k) => {
    setBrisana(null);
    setUrejana(k);
    setNovoIme(k.naziv);
    setNapaka('');
  };


  const potrdiPreimenovanje = async () => {
    const res = await fetch(`${URL}/${urejana.id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ naziv: novoIme })
    });
    if (!res.ok) {
      setNapaka('Ime je prazno, predolgo ali že obstaja.');
      return;
    }
    setUrejana(null);
    nalozi();
  };


  const potrdiBrisanje = async () => {
    const res = await fetch(`${URL}/${brisana.id}`, { method: 'DELETE' });
    setNapaka(res.ok ? '' : res.status === 409 ? 'Kategorije ni mogoče izbrisati, ker ima stroške.' : 'Brisanje ni uspelo.');
    setBrisana(null);
    nalozi();
  };

  return (
    <div style={{ maxWidth: 500 }}>
      <h2>Upravljanje kategorij</h2>

      {urejana && (
        <div style={{ border: '1px solid #ccc', borderRadius: 6, padding: 12, marginBottom: 12 }}>
          <strong>Preimenuj kategorijo "{urejana.naziv}"</strong>
          <div style={{ marginTop: 8 }}>
            <input value={novoIme} onChange={e => setNovoIme(e.target.value)} autoFocus />
            <button onClick={potrdiPreimenovanje} style={{ marginLeft: 8 }}>Potrdi</button>
            <button onClick={() => setUrejana(null)} style={{ marginLeft: 4 }}>Prekliči</button>
          </div>
        </div>
      )}

      {brisana && (
        <div style={{ border: '1px solid #ccc', borderRadius: 6, padding: 12, marginBottom: 12 }}>
          <strong>Izbrišem kategorijo "{brisana.naziv}"?</strong>
          <div style={{ marginTop: 8 }}>
            <button onClick={potrdiBrisanje} style={{ color: '#b00020' }}>Izbriši</button>
            <button onClick={() => setBrisana(null)} style={{ marginLeft: 4 }}>Prekliči</button>
          </div>
        </div>
      )}

      {napaka && <p style={{ color: 'red' }}>{napaka}</p>}

      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ textAlign: 'left', borderBottom: '2px solid #ccc' }}>
            <th style={{ padding: 8 }}>Kategorija</th>
            <th style={{ padding: 8, textAlign: 'right' }}>Akcije</th>
          </tr>
        </thead>
        <tbody>
          {kategorije.map(k => (
            <tr key={k.id} style={{ borderBottom: '1px solid #eee' }}>
              <td style={{ padding: 8 }}>{k.naziv}</td>
              <td style={{ padding: 8, textAlign: 'right' }}>
                <button onClick={() => odpriPanel(k)} style={{ marginRight: 8 }}>Preimenuj</button>
                <button onClick={() => { setUrejana(null); setBrisana(k); }} style={{ color: '#b00020' }}>Izbriši</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default UpravljanjeKategorijStran;