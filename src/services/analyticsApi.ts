import api from "./api";

export interface StorageAnalytics {
    totalFiles: number;
    totalVersions: number;
    logicalBytes: number;
    physicalBytes: number;
    savedBytes: number;
    duplicateGroups: number;
    linkedFiles: number;
}

export const getStorageAnalytics = async (): Promise<StorageAnalytics> => {
    const response = await api.get<StorageAnalytics>("/analytics/storage");
    return response.data;
};