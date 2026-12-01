import { useState, useEffect } from 'react';

const URL = 'http://localhost:8080/kategorije';

function UpravljanjeKategorijStran() {
  const [kategorije, setKategorije] = useState([]);
  const [napaka, setNapaka] = useState('');

  const nalozi = () => {
    fetch(URL)
      .then(r => r.json())
      .then(setKategorije)
      .catch(() => setNapaka('Kategorij ni bilo mogoče naložiti.'));
  };

  useEffect(() => { nalozi(); }, []);

  const preimenuj = async (k) => {
    const ime = prompt('Novo ime kategorije:', k.naziv);
    if (ime === null) return;
    const res = await fetch(`${URL}/${k.id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ naziv: ime })
    });
    setNapaka(res.ok ? '' : 'Napaka: ime je prazno, predolgo ali že obstaja.');
    nalozi();
  };

  const izbrisi = async (k) => {
    if (!confirm(`Izbrišem kategorijo "${k.naziv}"?`)) return;
    const res = await fetch(`${URL}/${k.id}`, { method: 'DELETE' });
    setNapaka(res.ok ? '' : 'Brisanje ni uspelo.');
    nalozi();
  };

  return (
    <div>
      <h2>Upravljanje kategorij</h2>
      {napaka && <p style={{ color: 'red' }}>{napaka}</p>}
      <ul>
        {kategorije.map(k => (
          <li key={k.id}>
            {k.naziv}{' '}
            <button onClick={() => preimenuj(k)}>Preimenuj</button>
            <button onClick={() => izbrisi(k)}>Izbriši</button>
          </li>
        ))}
      </ul>
    </div>
  );
}

export default UpravljanjeKategorijStran;