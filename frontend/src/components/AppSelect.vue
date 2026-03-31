<template>
  <div class="app-select-wrapper">
    <select
      :value="modelValue"
      @change="$emit('update:modelValue', ($event.target as HTMLSelectElement).value)"
      :required="required"
      class="app-select"
    >
      <option disabled value="">{{ placeholder }}</option>
      <option v-for="option in options" :key="option" :value="option">
        {{ option }}
      </option>
    </select>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  modelValue: string;
  options: string[];
  placeholder?: string;
  required?: boolean;
}>();

defineEmits<{
  (e: 'update:modelValue', value: string): void;
}>();
</script>

<style scoped lang="scss">
.app-select {
  width: 100%;
  padding: 12px;
  border: 1px solid #ced3d8;
  border-radius: 4px;
  box-sizing: border-box;
  font-size: 14px;
  outline: none;
  font-family: inherit;
  background-color: white;

  &:focus {
    border-color: #ff3b5c;
  }
}
</style>