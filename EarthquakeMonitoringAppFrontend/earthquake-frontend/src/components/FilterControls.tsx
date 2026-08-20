import { useState } from 'react';

interface FilterControlsProps {
    onShowAll: () => void;
    onFilterByMagnitude: () => void;
    onFilterAfterTime: (epochMillis: number) => void;
}

function FilterControls({ onShowAll, onFilterByMagnitude, onFilterAfterTime }: FilterControlsProps) {
    const [dateTime, setDateTime] = useState<string>('');

    const handleTimeFilter = () => {
        if (!dateTime) return;
        const epochMillis = new Date(dateTime).getTime();
        onFilterAfterTime(epochMillis);
    };

    return (
        <div className="filter-controls">
            <button onClick={onShowAll}>All Earthquakes</button>
            <button onClick={onFilterByMagnitude}>Magnitude Above 2.0</button>

            <div className="time-filter">
                <input
                    type="datetime-local"
                    value={dateTime}
                    onChange={(e) => setDateTime(e.target.value)}
                />
                <button onClick={handleTimeFilter}>Filter by Time</button>
            </div>
        </div>
    );
}

export default FilterControls;