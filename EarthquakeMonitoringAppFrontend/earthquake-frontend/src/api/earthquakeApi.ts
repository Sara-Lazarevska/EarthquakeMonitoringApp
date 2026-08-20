import axios from 'axios';
import type { Earthquake } from '../types/Earthquake';

const BASE_URL = 'http://localhost:8080/api/earthquakes';

export const earthquakeApi = {
    refresh: async (): Promise<Earthquake[]> => {
        const res = await axios.get<Earthquake[]>(`${BASE_URL}/refresh`);
        return res.data;
    },

    getAll: async (): Promise<Earthquake[]> => {
        const res = await axios.get<Earthquake[]>(BASE_URL);
        return res.data;
    },

    filterByMagnitude: async (): Promise<Earthquake[]> => {
        const res = await axios.get<Earthquake[]>(`${BASE_URL}/filter`);
        return res.data;
    },

    getAfterTime: async (epochMillis: number): Promise<Earthquake[]> => {
        const res = await axios.get<Earthquake[]>(`${BASE_URL}/after`, {
            params: { time: epochMillis }
        });
        return res.data;
    },

    deleteByUsgsId: async (usgsId: string): Promise<void> => {
        await axios.delete(`${BASE_URL}/${usgsId}`);
    }
};