<template>
  <div class="catalog-view">
    <div class="form-card">
      <h2>Fill the form below for catalog request</h2>

      <div v-if="successMessage" class="alert success">
        {{ successMessage }} <br />
        <strong v-if="requestId">Request ID: {{ requestId }}</strong>
        <p v-if="shopifyOrderNumber">Order Number: {{ shopifyOrderNumber }}</p>
      </div>

      <div v-if="errorMessage" class="alert error">
        {{ errorMessage }}
      </div>

      <form @submit.prevent="handleSubmit">
        <div class="form-row">
          <div class="input-container">
            <AppInput v-model="formData.firstName" placeholder="First Name" required />
            <span class="validation-error" v-if="errors.firstName">{{ errors.firstName }}</span>
          </div>
          <div class="input-container">
            <AppInput v-model="formData.lastName" placeholder="Last Name" required />
            <span class="validation-error" v-if="errors.lastName">{{ errors.lastName }}</span>
          </div>
        </div>

        <AppInput v-model="formData.company" placeholder="Company" required />
        <AppInput v-model="formData.jobTitle" placeholder="Job Title" required />
        <AppInput v-model="formData.email" type="email" placeholder="Email" required />
        
        <div class="input-container">
          <AppInput v-model="formData.phone" placeholder="Phone (Numbers Only)" required />
          <span class="validation-error" v-if="errors.phone">{{ errors.phone }}</span>
        </div>
        
        <AppInput v-model="formData.address" placeholder="Address" required />

        <div class="form-row">
          <div class="input-container">
            <AppInput v-model="formData.city" placeholder="City" required />
            <span class="validation-error" v-if="errors.city">{{ errors.city }}</span>
          </div>
          <div class="input-container">
            <AppSelect
              v-model="formData.country"
              :options="['United States', 'Canada']"
              placeholder="Country"
              required
            />
          </div>
        </div>

        <div class="form-row">
          <div class="input-container">
            <AppSelect 
              v-model="formData.state" 
              :options="stateOptions" 
              placeholder="State/Province" 
              required 
            />
          </div>
          <div class="input-container">
            <AppInput v-model="formData.zip" placeholder="Zip/Postal Code" required />
            <span class="validation-error" v-if="errors.zip">{{ errors.zip }}</span>
          </div>
        </div>

        <textarea v-model="formData.notes" class="native-textarea" placeholder="Notes"></textarea>

        <AppCheckbox
          v-model="formData.physicalCatalog"
          id="physical-catalog"
          label="Request Physical Catalog"
        />

        <div class="radio-group">
          <label>Email Others</label>
          <div class="radio-options">
            <input type="radio" id="yes" :value="true" v-model="formData.emailOthers" />
            <label for="yes">Yes</label>
            <input type="radio" id="no" :value="false" v-model="formData.emailOthers" />
            <label for="no">No</label>
          </div>
        </div>

        <div v-if="formData.emailOthers" class="input-container">
          <textarea
            v-model="formData.emailOthersAddresses"
            class="native-textarea"
            placeholder="Please specify the email addresses (comma-separated)"
            required
          ></textarea>
          <span class="validation-error" v-if="errors.emailOthers">{{ errors.emailOthers }}</span>
        </div>

        <button class="submit-btn" type="submit" :disabled="isSubmitting">
          {{ isSubmitting ? 'PROCESSING...' : 'REQUEST DIGITAL CATALOG' }}
        </button>
      </form>

      <div class="maps-container">
        <iframe
          width="100%"
          height="200"
          frameborder="0"
          style="border: 0"
          src="https://maps.google.com/maps?q=Restaurantware&t=&z=13&ie=UTF8&iwloc=&output=embed"
          allowfullscreen
        >
        </iframe>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue' // REMOVED onMounted
import type { CatalogRequestPayload } from '../types/catalog'
import { submitCatalogRequest } from '../api/catalogApi'

import AppInput from '../components/AppInput.vue'
import AppSelect from '../components/AppSelect.vue'
import AppCheckbox from '../components/AppCheckbox.vue'

const usStates = ['Alabama', 'Alaska', 'Arizona', 'Arkansas', 'California', 'Colorado', 'Connecticut', 'Delaware', 'Florida', 'Georgia', 'Hawaii', 'Idaho', 'Illinois', 'Indiana', 'Iowa', 'Kansas', 'Kentucky', 'Louisiana', 'Maine', 'Maryland', 'Massachusetts', 'Michigan', 'Minnesota', 'Mississippi', 'Missouri', 'Montana', 'Nebraska', 'Nevada', 'New Hampshire', 'New Jersey', 'New Mexico', 'New York', 'North Carolina', 'North Dakota', 'Ohio', 'Oklahoma', 'Oregon', 'Pennsylvania', 'Rhode Island', 'South Carolina', 'South Dakota', 'Tennessee', 'Texas', 'Utah', 'Vermont', 'Virginia', 'Washington', 'West Virginia', 'Wisconsin', 'Wyoming', 'District of Columbia'];
const caProvinces = ['Alberta', 'British Columbia', 'Manitoba', 'New Brunswick', 'Newfoundland and Labrador', 'Nova Scotia', 'Ontario', 'Prince Edward Island', 'Quebec', 'Saskatchewan', 'Northwest Territories', 'Nunavut', 'Yukon'];

const formData = reactive<CatalogRequestPayload>({
  firstName: '', lastName: '', company: '', jobTitle: '', email: '', phone: '',
  address: '', city: '', state: '', zip: '', country: '', notes: '',
  physicalCatalog: false, emailOthers: false, emailOthersAddresses: '', captchaToken: '',
})

const isSubmitting = ref(false)
const successMessage = ref('')
const errorMessage = ref('')
const requestId = ref('')
const errors = reactive<Record<string, string>>({})
const shopifyOrderNumber = ref('')

const stateOptions = computed(() => {
  if (formData.country === 'United States') return usStates;
  if (formData.country === 'Canada') return caProvinces;
  return [];
});

watch(() => formData.country, () => {
  formData.state = '';
});

// REMOVED: onMounted hook completely

// === VALIDATION LOGIC ===
const validateForm = (): boolean => {
  Object.keys(errors).forEach(key => delete errors[key]);
  let isValid = true;

  const nameRegex = /^[a-zA-Z\s\-']+$/;
  if (!nameRegex.test(formData.firstName)) {
    errors.firstName = 'No special characters or numbers allowed.';
    isValid = false;
  }
  if (!nameRegex.test(formData.lastName)) {
    errors.lastName = 'No special characters or numbers allowed.';
    isValid = false;
  }
  if (!nameRegex.test(formData.city)) {
    errors.city = 'No special characters or numbers allowed.';
    isValid = false;
  }

  const phoneRegex = /^\d+$/;
  if (!phoneRegex.test(formData.phone)) {
    errors.phone = 'Phone must contain only numbers (no dashes or spaces).';
    isValid = false;
  }

  const zipRegex = /^(\d{5}(-\d{4})?|[A-Za-z]\d[A-Za-z]\s?\d[A-Za-z]\d)$/;
  if (!zipRegex.test(formData.zip)) {
    errors.zip = 'Please enter a valid US or CA Zip/Postal code.';
    isValid = false;
  }

  if (formData.emailOthers && formData.emailOthersAddresses) {
    const emails = formData.emailOthersAddresses.split(',').map(e => e.trim());
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/; 
    for (const email of emails) {
      if (!emailRegex.test(email)) {
        errors.emailOthers = `Invalid email found: ${email}`;
        isValid = false;
        break; 
      }
    }
  }

  return isValid;
};

const handleSubmit = async () => {
  successMessage.value = '';
  errorMessage.value = '';

  if (!validateForm()) {
    return;
  }

  isSubmitting.value = true;
  const siteKey = import.meta.env.VITE_SITE_KEY; // Fetch the v3 site key

  try {
    // === V3 CAPTCHA EXECUTION ===
    if ((window as any).grecaptcha) {
      // Execute returns a promise containing the token
      formData.captchaToken = await (window as any).grecaptcha.execute(siteKey, { action: 'catalog_request' });
    }

    if (!formData.captchaToken) {
      errorMessage.value = 'CAPTCHA failed to load. Please refresh the page.';
      isSubmitting.value = false;
      return;
    }

    // Submit to backend
    const result = await submitCatalogRequest(formData);
    successMessage.value = result.message || 'Success!';
    requestId.value = result.request_id || '';
    shopifyOrderNumber.value = result.shopify_order_number || ''
    
    
    resetForm();
  } catch (error: any) {
    errorMessage.value = error.message;
  } finally {
    isSubmitting.value = false;
  }
}

const resetForm = () => {
  Object.assign(formData, {
    firstName: '', lastName: '', company: '', jobTitle: '', email: '', phone: '',
    address: '', city: '', state: '', zip: '', country: '', notes: '',
    physicalCatalog: false, emailOthers: false, emailOthersAddresses: '', captchaToken: '',
    
  });
  Object.keys(errors).forEach(key => delete errors[key]); 
  shopifyOrderNumber.value = ''

}
</script>

<style lang="scss" scoped>
$primary-color: #ff3b5c;
$border-color: #ced3d8;

.catalog-view {
  background-image: url('https://catalogrequest.restaurantware.com/assets/images/background.jpg');
  background-size: cover;
  background-position: center;
  height: 100vh; 
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 10px; 

  .form-card {
    background: rgba(255, 255, 255, 0.5); 
    padding: 20px 30px;
    border-radius: 8px;
    max-width: 550px;
    width: 100%;
    max-height: 95vh; 
    overflow-y: auto; 
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);

    h2 {
      text-align: center;
      margin-bottom: 15px;
      font-size: 1.2rem;
      color: #333;
    }

    form > * {
      margin-bottom: 12px;
    }

    .form-row {
      display: flex;
      gap: 15px; 
      margin-bottom: 12px;

      & > * {
        flex: 1; 
      }
    }

    .input-container {
      display: flex;
      flex-direction: column;
      width: 100%; 
      
      .validation-error {
        color: #d9534f;
        font-size: 11px;
        margin-top: 4px;
        font-weight: bold;
      }
    }

    .native-textarea {
      width: 100%;
      padding: 10px;
      border: 1px solid $border-color;
      border-radius: 4px;
      box-sizing: border-box;
      font-size: 14px;
      outline: none;
      min-height: 60px; 
      resize: vertical;

      &:focus {
        border-color: $primary-color;
      }
    }

    .submit-btn {
      width: 100%;
      padding: 12px; 
      background-color: $primary-color;
      color: white;
      border: none;
      border-radius: 4px;
      font-weight: bold;
      cursor: pointer;
      
      &:hover:not(:disabled) {
        background-color: darken($primary-color, 10%);
      }
      
      &:disabled {
        background-color: #ccc;
        cursor: not-allowed;
      }
    }
    
    
  }
}


.alert {
  padding: 15px;
  margin-bottom: 20px;
  border-radius: 4px;
  font-size: 14px;
  text-align: center;
  line-height: 1.5;

  &.success {
    background-color: #d4edda;
    color: #155724;
    border: 1px solid #c3e6cb;
  }

  &.error {
    background-color: #f8d7da;
    color: #721c24;
    border: 1px solid #f5c6cb;
    font-weight: bold;
  }
}
</style>