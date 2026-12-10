<template>
  <!-- SKU 选择的提示框 -->
  <detail-cell label="选择" :value="value" />
</template>

<script setup>
  import { computed } from 'vue';
  import detailCell from './detail-cell.vue';

  const props = defineProps({
    modelValue: {
      type: Array,
      default() {
        return [];
      },
    },
    sku: {
      type: Object
    }
  });
  const value = computed(() => {
    if (!props.sku?.id) {
      return '请选择商品规格';
    }
    const properties = props.sku.properties.filter(
      (property) => !(property.propertyName === '默认' && property.valueName === '默认'),
    );
    if (!properties.length) {
      return '默认规格';
    }
    return properties
      .map((property) => `${property.propertyName}:${property.valueName}`)
      .join(' ');
  });
</script>
