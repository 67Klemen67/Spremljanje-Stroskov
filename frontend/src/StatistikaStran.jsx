import { useCallback, useEffect, useRef, useState } from 'react';
import {
  ResponsiveContainer, PieChart, Pie, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid,
} from 'recharts';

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

const odstotek = (x) =>
  `${x.toLocaleString('sl-SI', { minimumFractionDigits: 2, maximumFractionDigits: 2 })} %`;

// Pozitivnim spremembam doda predznak +, null (prvi mesec) prikaže kot –
const sPredznakom = (x, oblikuj) => (x == null ? '–' : `${x > 0 ? '+' : ''}${oblikuj(x)}`);

// "2026-02" -> "feb. 2026"
const imeMeseca = (mesec) => {
  const [leto, m] = mesec.split('-').map(Number);
  return new Intl.DateTimeFormat('sl-SI', { month: 'short', year: 'numeric' })
    .format(new Date(leto, m - 1, 1));
};

const BARVE = ['#4e79a7', '#f28e2b', '#e15759', '#76b7b2', '#59a14f', '#edc948', '#b07aa1', '#ff9da7', '#9c755f', '#bab0ac'];

const tabela = { borderCollapse: 'collapse', width: '100%', textAlign: 'left', marginTop: '10px' };
const celica = { border: '1px solid #ccc', padding: '6px 10px' };
const desno = { ...celica, textAlign: 'right' };

function GrafKategorij({ kategorije }) {
  // Recharts barvo rezine prebere iz polja fill posameznega vnosa
  const podatkiGrafa = kategorije.map((k, i) => ({ ...k, fill: BARVE[i % BARVE.length] }));

  return (
    <div style={{ marginTop: '24px' }}>
      <h3>Poraba po kategorijah</h3>
      <ResponsiveContainer width="100%" height={300}>
        <PieChart>
          <Pie data={podatkiGrafa} dataKey="skupniZnesek" nameKey="kategorija" outerRadius={110}
            label={({ payload }) => `${payload.kategorija} (${odstotek(payload.delez)})`} />
          <Tooltip formatter={(vrednost, ime, { payload }) =>
            [`${evro.format(vrednost)} (${odstotek(payload.delez)})`, ime]} />
        </PieChart>
      </ResponsiveContainer>

      {/* Seznam je že razvrščen padajoče po znesku (zaledje) */}
      <table style={tabela}>
        <thead>
          <tr><th style={celica}>Kategorija</th><th style={desno}>Znesek</th><th style={desno}>Delež</th></tr>
        </thead>
        <tbody>
          {podatkiGrafa.map((k) => (
            <tr key={k.kategorija}>
              <td style={celica}>
                <span style={{ display: 'inline-block', width: '10px', height: '10px', marginRight: '6px',
                  backgroundColor: k.fill }} />
                {k.kategorija}
              </td>
              <td style={desno}>{evro.format(k.skupniZnesek)}</td>
              <td style={desno}>{odstotek(k.delez)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function GrafMesecev({ meseci }) {
  const podatkiGrafa = meseci.map((m) => ({ ...m, ime: imeMeseca(m.mesec) }));

  return (
    <div style={{ marginTop: '24px' }}>
      <h3>Poraba po mesecih</h3>
      <ResponsiveContainer width="100%" height={300}>
        <BarChart data={podatkiGrafa} margin={{ top: 10, right: 10, left: 10, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis dataKey="ime" />
          <YAxis tickFormatter={(v) => `${v} €`} />
          <Tooltip formatter={(vrednost) => [evro.format(vrednost), 'Poraba']} />
          <Bar dataKey="skupniZnesek" fill="#4e79a7" />
        </BarChart>
      </ResponsiveContainer>

      <table style={tabela}>
        <thead>
          <tr>
            <th style={celica}>Mesec</th>
            <th style={desno}>Poraba</th>
            <th style={desno}>Sprememba (€)</th>
            <th style={desno}>Sprememba (%)</th>
          </tr>
        </thead>
        <tbody>
          {podatkiGrafa.map((m) => (
            <tr key={m.mesec}>
              <td style={celica}>{m.ime}</td>
              <td style={desno}>{evro.format(m.skupniZnesek)}</td>
              <td style={desno}>{sPredznakom(m.spremembaZnesek, evro.format)}</td>
              <td style={desno}>{sPredznakom(m.spremembaOdstotek, odstotek)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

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

  // Številka zadnjega zahtevka: odgovor starejšega zahtevka (hitro preklapljanje obdobij) se zavrže
  const zadnjiZahtevek = useRef(0);

  const nalozi = useCallback(async ({ od, doDatuma }) => {
    const id = ++zadnjiZahtevek.current;
    setNapaka('');
    setPonovi(false);
    setPodatki(null);

    // Preverjanje na obličju, še preden pošljemo zahtevo
    if (!od || !doDatuma || od > doDatuma) {
      setNalaganje(false);
      setNapaka('Izberi oba datuma. Datum »od« ne sme biti kasnejši od datuma »do«.');
      return;
    }

    setNalaganje(true);
    try {
      const odgovor = await fetch(`${URL_STATISTIKA}?od=${od}&do=${doDatuma}`);
      if (id !== zadnjiZahtevek.current) return;

      if (odgovor.status === 400) {
        // Neveljaven zahtevek: prikaži opis napake iz zaledja, ponovni poskus nima smisla
        const telo = await odgovor.json().catch(() => ({}));
        if (id !== zadnjiZahtevek.current) return;
        setNapaka(telo.napaka || 'Neveljavno časovno obdobje.');
        return;
      }
      if (!odgovor.ok) throw new Error(`Napaka zaledja (${odgovor.status})`);

      const json = await odgovor.json();
      if (id !== zadnjiZahtevek.current) return;
      setPodatki(json);
    } catch {
      if (id !== zadnjiZahtevek.current) return;
      setNapaka('Statistike ni bilo mogoče naložiti. Preveri, ali zaledje teče.');
      setPonovi(true);
    } finally {
      if (id === zadnjiZahtevek.current) setNalaganje(false);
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

          {/* Grafa se ne izrišeta, če v obdobju ni stroškov */}
          {podatki.porabaPoKategorijah.length > 0 && (
            <GrafKategorij kategorije={podatki.porabaPoKategorijah} />
          )}
          {podatki.mesecnaPoraba.length > 0 && <GrafMesecev meseci={podatki.mesecnaPoraba} />}
        </>
      )}
    </section>
  );
}

export default StatistikaStran;
