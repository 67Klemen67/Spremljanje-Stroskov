import { useCallback, useEffect, useState } from 'react';

const URL = 'http://localhost:8080/pregled/poraba';

function PorabaPoKategorijahStran() {
  const [poraba, setPoraba] = useState([]);
  const [nalaganje, setNalaganje] = useState(true);
  const [napaka, setNapaka] = useState('');

  const naloziPorabo = useCallback(async () => {
    setNalaganje(true);
    setNapaka('');

    try {
      const response = await fetch(URL);

      if (!response.ok) {
        throw new Error('Zaledje je vrnilo napako.');
      }

      const podatki = await response.json();

      if (!Array.isArray(podatki)) {
        throw new Error('Odgovor zaledja ni veljaven.');
      }

      setPoraba(podatki);
    } catch {
      setNapaka(
        'Porabe ni bilo mogoče naložiti. Preveri povezavo in poskusi znova.'
      );
    } finally {
      setNalaganje(false);
    }
  }, []);

  useEffect(() => {
    naloziPorabo();
  }, [naloziPorabo]);

  const formatirajZnesek = (znesek) =>
    new Intl.NumberFormat('sl-SI', {
      style: 'currency',
      currency: 'EUR'
    }).format(znesek);

  return (
    <section>
      <h2>Poraba po kategorijah</h2>

      {nalaganje && <p role="status">Nalagam porabo ...</p>}

      {napaka && (
        <div>
          <p role="alert">{napaka}</p>
          <button type="button" onClick={naloziPorabo}>
            Poskusi znova
          </button>
        </div>
      )}

      {!nalaganje && !napaka && poraba.length === 0 && (
        <p>Ni zabeleženih stroškov.</p>
      )}

      {!nalaganje && !napaka && poraba.length > 0 && (
        <>
          <table
            border="1"
            cellPadding="8"
            style={{ borderCollapse: 'collapse', width: '100%', textAlign: 'left' }}
          >
            <thead>
              <tr>
                <th>Kategorija</th>
                <th>Skupaj</th>
                <th>Delež</th>
              </tr>
            </thead>
            <tbody>
              {poraba.map((vrstica) => (
                <tr key={vrstica.kategorija}>
                  <td>{vrstica.kategorija}</td>
                  <td>{formatirajZnesek(vrstica.skupniZnesek)}</td>
                  <td>{Number(vrstica.delez).toFixed(2)} %</td>
                </tr>
              ))}
            </tbody>
          </table>

          <p>
            <strong>Skupna poraba:</strong>{' '}
            {formatirajZnesek(
              poraba.reduce((vsota, vrstica) => vsota + vrstica.skupniZnesek, 0)
            )}
          </p>
        </>
      )}
    </section>
  );
}

export default PorabaPoKategorijahStran;