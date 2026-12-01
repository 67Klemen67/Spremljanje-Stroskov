import { useState, useEffect, useCallback } from 'react';

const PRORACUN_URL = 'http://localhost:8080/proracun';

const trenutniMesec = () => {
  const zdaj = new Date();
  const leto = zdaj.getFullYear();
  const mesec = String(zdaj.getMonth() + 1).padStart(2, '0');
  return `${leto}-${mesec}`;
};

const izracunajObdobje = (mesecNiz) => {
  const [leto, mesec] = mesecNiz.split('-').map(Number);
  const zadnjiDan = new Date(leto, mesec, 0).getDate();
  const mm = String(mesec).padStart(2, '0');
  const dd = String(zadnjiDan).padStart(2, '0');
  return {
    zacetek: `${leto}-${mm}-01`,
    konec: `${leto}-${mm}-${dd}`
  };
};

// Pretvorba ISO datuma (YYYY-MM-DD) v slovenski zapis (DD.MM.YYYY)
const formatirajDatum = (isoDatum) => {
  if (!isoDatum) return '';
  const [leto, mesec, dan] = isoDatum.split('-');
  return `${dan}.${mesec}.${leto}`;
};

function ProracunStran() {
  const [proracun, setProracun] = useState(null);
  const [vnosZneska, setVnosZneska] = useState('');
  const [izbranoObdobje, setIzbranoObdobje] = useState(trenutniMesec);
  const [napaka, setNapaka] = useState('');
  const [potrditev, setPotrditev] = useState('');
  const [shranjevanje, setShranjevanje] = useState(false);

  const naloziProracun = useCallback(async () => {
    setNapaka('');
    setPotrditev('');
    try {
      const { zacetek, konec } = izracunajObdobje(izbranoObdobje);
      const res = await fetch(`${PRORACUN_URL}?zacetek=${zacetek}&konec=${konec}`);

      if (res.status === 404) {
        setProracun(null);
        setVnosZneska('');
        return;
      }

      if (!res.ok) {
        throw new Error('Proračuna ni bilo mogoče naložiti.');
      }

      const data = await res.json();
      setProracun(data);
      setVnosZneska(String(data.znesek));
    } catch (error) {
      setNapaka('Napaka pri povezavi z zaledjem pri nalaganju proračuna.');
    }
  }, [izbranoObdobje]);

  useEffect(() => {
    naloziProracun();
  }, [naloziProracun]);

  const shraniProracun = async (e) => {
    e.preventDefault();
    setPotrditev('');

    const vrednost = Number(vnosZneska);
    if (vnosZneska.trim() === '' || !Number.isFinite(vrednost) || vrednost <= 0) {
      setNapaka('Vnesi veljaven pozitiven znesek proračuna (večji od 0).');
      return;
    }

    const { zacetek, konec } = izracunajObdobje(izbranoObdobje);
    setShranjevanje(true);

    try {
      const res = await fetch(PRORACUN_URL, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          znesek: vrednost,
          zacetekObdobja: zacetek,
          konecObdobja: konec
        })
      });

      if (!res.ok) {
        const errData = await res.json().catch(() => null);
        setNapaka(errData?.napaka || 'Proračuna ni bilo mogoče shraniti.');
        return;
      }

      const shranjen = await res.json();
      setProracun(shranjen);
      setVnosZneska(String(shranjen.znesek));
      setNapaka('');
      setPotrditev('Proračun za izbrano obdobje je bil uspešno shranjen.');
    } catch (error) {
      setNapaka('Napaka pri povezavi z zaledjem pri shranjevanju proračuna.');
    } finally {
      setShranjevanje(false);
    }
  };

  const tekociMesec = trenutniMesec();

  return (
    <div style={{ marginTop: '20px', padding: '16px', border: '1px solid #ddd', borderRadius: '6px' }}>
      <h2>Nastavitev mesečnega proračuna</h2>

      <div style={{ marginBottom: '15px', display: 'flex', gap: '10px', alignItems: 'center' }}>
        <label htmlFor="obdobje-proracuna">Izberi mesec: </label>
        <input
          id="obdobje-proracuna"
          type="month"
          value={izbranoObdobje}
          onChange={e => setIzbranoObdobje(e.target.value)}
        />
        {izbranoObdobje !== tekociMesec && (
          <button type="button" onClick={() => setIzbranoObdobje(tekociMesec)}>
            Trenutni mesec
          </button>
        )}
      </div>

      <form onSubmit={shraniProracun} noValidate style={{ display: 'flex', gap: '10px', alignItems: 'center', marginBottom: '15px' }}>
        <label htmlFor="znesek-proracuna">Znesek proračuna (€): </label>
        <input
          id="znesek-proracuna"
          type="number"
          step="0.01"
          placeholder="npr. 500"
          value={vnosZneska}
          onChange={e => {
            setVnosZneska(e.target.value);
            if (napaka) setNapaka('');
            if (potrditev) setPotrditev('');
          }}
        />
        <button type="submit" disabled={shranjevanje}>
          {shranjevanje ? 'Shranjujem...' : 'Shrani proračun'}
        </button>
      </form>

      {napaka && (
        <p role="alert" style={{ color: '#b00020', fontWeight: 'bold' }}>
          {napaka}
        </p>
      )}

      {potrditev && (
        <p role="status" style={{ color: '#1b5e20', fontWeight: 'bold' }}>
          {potrditev}
        </p>
      )}

      {proracun ? (
        <div style={{ marginTop: '15px', padding: '10px', backgroundColor: '#f4f4f4', borderRadius: '4px' }}>
          <p style={{ margin: '4px 0' }}>
            <strong>Obdobje:</strong> {formatirajDatum(proracun.zacetekObdobja)} – {formatirajDatum(proracun.konecObdobja)}
          </p>
          <p style={{ margin: '4px 0' }}>
            <strong>Nastavljen proračun:</strong> {Number(proracun.znesek).toFixed(2)} €
          </p>
        </div>
      ) : (
        <p style={{ color: '#555' }}>Za izbrano obdobje proračun še ni nastavljen.</p>
      )}
    </div>
  );
}

export default ProracunStran;