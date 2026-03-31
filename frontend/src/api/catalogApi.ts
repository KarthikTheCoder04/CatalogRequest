import axios from 'axios';
import type { CatalogRequestPayload, CatalogResponse } from '../types/catalog';


const API_BASE_URL = import.meta.env.VITE_SPRING_URL; 

export const submitCatalogRequest = async (payload: CatalogRequestPayload): Promise<CatalogResponse> => {
  try {
    const response = await axios.post<CatalogResponse>(`${API_BASE_URL}/catalog-request`, payload);
    return response.data;
  } catch (error: any) {
    // Axios wraps backend errors inside error.response
    if (error.response && error.response.data) {
      throw new Error(error.response.data.error || 'An unexpected error occurred during submission.');
    }
    throw new Error('Network error. Please make sure the backend is running.');
  }
};