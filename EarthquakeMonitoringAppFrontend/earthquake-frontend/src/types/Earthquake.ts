export interface Earthquake {
    id: number;
    usgsId: string;
    magnitude: number | null;
    magType: string | null;
    place: string | null;
    title: string | null;
    eventTime: number | null;
    longitude: number | null;
    latitude: number | null;
    depth: number | null;
}