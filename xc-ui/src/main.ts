import { createApp } from "vue";
import { createPinia } from "pinia";
import ElementPlus from "element-plus";
import zhCn from "element-plus/es/locale/lang/zh-cn";
import "element-plus/dist/index.css";
import { hasPermi } from "@/utils/permission";
import { registerElementIcons } from "@/utils/icons";
import App from "./App.vue";
import router from "./router";
import "./assets/styles/theme.scss";
import "./assets/styles/index.scss";

const app = createApp(App);
app.use(createPinia());
app.use(router);
app.use(ElementPlus, { locale: zhCn });
registerElementIcons(app);
app.directive("hasPermi", {
  mounted(el, binding) {
    if (!hasPermi(String(binding.value || ""))) {
      el.parentNode?.removeChild(el);
    }
  }
});
app.mount("#app");
