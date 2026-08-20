import { useState, useEffect } from 'react';
import { earthquakeApi } from './api/earthquakeApi';
import type { Earthquake } from './types/Earthquake';
import EarthquakeTable from './components/EarthquakeTable';
import EarthquakeMap from './components/EarthquakeMap';
import FilterControls from './components/FilterControls';
import 'leaflet/dist/leaflet.css';
import './App.css';

function App() {
  const [earthquakes, setEarthquakes] = useState<Earthquake[]>([]);
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  const loadLatest = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await earthquakeApi.refresh();
      setEarthquakes(data);
    } catch (err) {
      setError('Failed to load earthquake data.');
    } finally {
      setLoading(false);
    }
  };

  const handleShowAll = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await earthquakeApi.getAll();
      setEarthquakes(data);
    } catch (err) {
      setError('Failed to load earthquake data.');
    } finally {
      setLoading(false);
    }
  };

  const handleFilterByMagnitude = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await earthquakeApi.filterByMagnitude();
      setEarthquakes(data);
    } catch (err) {
      setError('Failed to filter earthquakes.');
    } finally {
      setLoading(false);
    }
  };

  const handleFilterAfterTime = async (epochMillis: number) => {
    setLoading(true);
    setError(null);
    try {
      const data = await earthquakeApi.getAfterTime(epochMillis);
      setEarthquakes(data);
    } catch (err) {
      setError('Failed to filter earthquakes by time.');
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (usgsId: string) => {
    try {
      await earthquakeApi.deleteByUsgsId(usgsId);
      setEarthquakes((prev) => prev.filter((eq) => eq.usgsId !== usgsId));
    } catch (err) {
      setError('Failed to delete the record.');
    }
  };

  useEffect(() => {
    loadLatest();
  }, []);

  return (
      <div className="app">
        <header className="app-header">
          <h1>Earthquake Monitoring Dashboard</h1>
          <p className="subtitle">Live earthquake data from the USGS API</p>
        </header>

        <FilterControls
            onShowAll={handleShowAll}
            onFilterByMagnitude={handleFilterByMagnitude}
            onFilterAfterTime={handleFilterAfterTime}
        />

        {loading && <p className="status-message">Loading...</p>}
        {error && <p className="status-message error">{error}</p>}

        <section className="table-section">
          <EarthquakeTable earthquakes={earthquakes} onDelete={handleDelete} />
        </section>

        <section className="map-section">
          <EarthquakeMap earthquakes={earthquakes} />
        </section>
      </div>
  );
}

export default App;