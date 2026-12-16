import { useCallback, useEffect, useState } from 'react';

const URL_STATISTIKA = 'http://localhost:8080/statistika';

// Lokalni datum v obliki YYYY-MM-DD (toISOString bi ga zaradi UTC lahko premaknil za dan)
const vNiz = (d) =>
  `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;

// Prednastavljena obdobja: '30d', '6m' ali '12m' (meseci se začnejo s prvim dnem)
const obdobje = (tip) => {
  const danes = new Date();
  const zacetek =
    tip === '30d'
      ? new Date(danes.getFullYear(), danes.getMonth(), danes.getDate() - 29)
      : new Date(danes.getFullYear(), danes.getMonth() - (tip === '6m' ? 5 : 11), 1);
  return { od: vNiz(zacetek), doDatuma: vNiz(danes) };
};

const evro = new Intl.NumberFormat('sl-SI', { style: 'currency', currency: 'EUR' });

function Kazalnik({ naslov, vrednost }) {
  return (
    <div style={{ flex: '1 1 200px', border: '1px solid #ccc', borderRadius: '6px', padding: '12px' }}>
      <div>{naslov}</div>
      <strong style={{ fontSize: '1.4em' }}>{vrednost}</strong>
    </div>
  );
}

function StatistikaStran() {
  const [vnos, setVnos] = useState(() => obdobje('30d'));
  const [podatki, setPodatki] = useState(null);
  const [nalaganje, setNalaganje] = useState(false);
  const [napaka, setNapaka] = useState('');
  const [ponovi, setPonovi] = useState(false);

  const nalozi = useCallback(async ({ od, doDatuma }) => {
    setNapaka('');
    setPonovi(false);
    setPodatki(null);

    // Preverjanje na obličju, še preden pošljemo zahtevo
    if (!od || !doDatuma || od > doDatuma) {
      setNapaka('Izberi oba datuma. Datum »od« ne sme biti kasnejši od datuma »do«.');
      return;
    }

    setNalaganje(true);
    try {
      const odgovor = await fetch(`${URL_STATISTIKA}?od=${od}&do=${doDatuma}`);
      if (!odgovor.ok) throw new Error('Napaka zaledja');
      setPodatki(await odgovor.json());
    } catch {
      setNapaka('Statistike ni bilo mogoče naložiti. Preveri, ali zaledje teče.');
      setPonovi(true);
    } finally {
      setNalaganje(false);
    }
  }, []);

  useEffect(() => {
    nalozi(obdobje('30d'));
  }, [nalozi]);

  const izberi = (tip) => {
    const novo = obdobje(tip);
    setVnos(novo);
    nalozi(novo);
  };

  const vrstica = { display: 'flex', gap: '10px', flexWrap: 'wrap', marginBottom: '12px' };

  return (
    <section>
      <h2>Statistika porabe</h2>

      <div style={vrstica}>
        <button type="button" onClick={() => izberi('30d')}>Zadnjih 30 dni</button>
        <button type="button" onClick={() => izberi('6m')}>Zadnjih 6 mesecev</button>
        <button type="button" onClick={() => izberi('12m')}>Zadnjih 12 mesecev</button>
      </div>

      <div style={vrstica}>
        <label>
          Od{' '}
          <input type="date" value={vnos.od}
            onChange={(e) => setVnos({ ...vnos, od: e.target.value })} />
        </label>
        <label>
          Do{' '}
          <input type="date" value={vnos.doDatuma}
            onChange={(e) => setVnos({ ...vnos, doDatuma: e.target.value })} />
        </label>
        <button type="button" onClick={() => nalozi(vnos)}>Prikaži</button>
      </div>

      {nalaganje && <p role="status">Nalagam statistiko ...</p>}
      {napaka && <p role="alert">{napaka}</p>}

      {ponovi && (
        <button type="button" onClick={() => nalozi(vnos)}>Poskusi znova</button>
      )}

      {podatki && (
        <>
          {podatki.porabaPoKategorijah.length === 0 && (
            <p>Za izbrano obdobje ni zabeleženih stroškov.</p>
          )}

          <div style={vrstica}>
            <Kazalnik naslov="Skupna poraba" vrednost={evro.format(podatki.skupnaPoraba)} />
            <Kazalnik naslov="Povprečna mesečna poraba"
              vrednost={evro.format(podatki.povprecnaMesecnaPoraba)} />
            <Kazalnik naslov="Največja kategorija"
              vrednost={podatki.najvecjaKategorija
                ? `${podatki.najvecjaKategorija.kategorija} (${evro.format(podatki.najvecjaKategorija.skupniZnesek)})`
                : '–'} />
          </div>

          {/* Tu pridejo grafi (#25) */}
        </>
      )}
    </section>
  );
}

export default StatistikaStran;
