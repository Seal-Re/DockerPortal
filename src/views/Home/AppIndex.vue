<template>
  <div class="content-card">
    <iframe
      :src="monitorUrl"  class="responsive-iframe"
      frameborder="0">
    </iframe>
  </div>
</template>

<script>
import { Monitor_url } from "@/monitor/base";

export default {
  data() {
    return {
      monitorUrl: Monitor_url
    };
  }
};
</script>

<style scoped>
.content-card {
  width: 100%;
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  height:100%;
  box-sizing: border-box;
}
.responsive-iframe {
  flex: 1;
  aspect-ratio:4 / 2;
  width: 100%;
}

</style>