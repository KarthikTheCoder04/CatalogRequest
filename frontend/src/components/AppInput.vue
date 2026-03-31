<template>
  <div class="app-input-wrapper">
    <input
      :type="type"
      :value="modelValue"
      @input="$emit('update:modelValue', ($event.target as HTMLInputElement).value)"
      :placeholder="placeholder"
      :required="required"
      class="app-input"
    />
  </div>
</template>

<script setup lang="ts">
defineProps<{
  modelValue: string
  type?: 'text' | 'email' | 'number' | 'password'
  placeholder?: string
  required?: boolean
}>()

defineEmits<{
  (e: 'update:modelValue', value: string): void
}>()
</script>

<style scoped lang="scss">
.app-input-wrapper {
  // Remove the hardcoded vertical margins here
  width: 100%; // Ensure it fills the container in a flex row

  .app-input {
    width: 100%;
    padding: 10px; // Slightly reduced padding for a tighter fit
    border: 1px solid #ced3d8;
    border-radius: 4px;
    box-sizing: border-box;
    font-size: 14px;
    outline: none;
    font-family: inherit;

    &:focus {
      border-color: #ff3b5c;
    }
  }
}
</style>
