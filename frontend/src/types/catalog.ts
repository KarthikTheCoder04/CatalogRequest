export interface CatalogRequestPayload {
  firstName: string;
  lastName: string;
  company: string;
  jobTitle: string;
  email: string;
  phone: string;
  address: string;
  city: string;
  state: string;
  zip: string;
  country: string;
  notes?: string;
  physicalCatalog: boolean;
  emailOthers: boolean;
  emailOthersAddresses?: string;
  captchaToken: string;
}

export interface CatalogResponse {
  success: boolean;
  message?: string;
  error?: string;
  request_id?: string;
  shopify_order_number?: string;
}