import type { App, Component } from "vue";
import * as ElementPlusIconsVue from "@element-plus/icons-vue";

const catalog = ElementPlusIconsVue as unknown as Record<string, Component>;

/** 若依旧 svg 名 → Element Plus 组件名。已有库不用改数据也能显示。 */
const aliases: Record<string, string> = {
  dashboard: "Odometer",
  system: "Setting",
  peoples: "UserFilled",
  "tree-table": "Grid",
  treetable: "Grid",
  dict: "Collection",
  log: "Document",
  job: "Timer",
  tree: "Share",
  build: "OfficeBuilding",
  monitor: "Monitor",
  tool: "SetUp",
  code: "EditPen",
  form: "Tickets",
  table: "Grid",
  nested: "Menu",
  password: "Lock",
  message: "ChatDotRound",
  email: "Message",
  education: "School",
  date: "Calendar",
  time: "Clock",
  server: "Coin",
  redis: "Coin",
  example: "HelpFilled",
  guide: "Guide",
  validcode: "CircleCheck",
  "valid-code": "CircleCheck",
  "404": "WarningFilled",
  bug: "WarnTriangleFilled",
  skill: "Medal",
  wechat: "ChatDotRound",
  qq: "ChatRound",
  size: "Rank",
  number: "Histogram",
  row: "Operation",
  eye: "View",
  "eye-open": "View"
};

/** 菜单选图标时优先展示这些，避免一打开就是两百多个。 */
export const commonIconNames = [
  "Odometer",
  "House",
  "Setting",
  "Menu",
  "User",
  "UserFilled",
  "Avatar",
  "Grid",
  "Collection",
  "Document",
  "Notebook",
  "Tickets",
  "List",
  "Monitor",
  "Histogram",
  "PieChart",
  "DataLine",
  "Search",
  "Plus",
  "Edit",
  "Delete",
  "View",
  "Refresh",
  "Download",
  "Upload",
  "Key",
  "Lock",
  "SwitchButton",
  "Warning",
  "CircleCheck",
  "Filter",
  "Calendar",
  "Clock",
  "Message",
  "OfficeBuilding",
  "Share",
  "SetUp",
  "Tools",
  "Coin",
  "Phone",
  "Location",
  "Bell",
  "Star",
  "Flag",
  "Picture",
  "Link",
  "HelpFilled"
];

export const allIconNames = Object.keys(catalog).sort();

export function resolveIconName(name?: string): string {
  if (!name || name === "#") {
    return "";
  }
  const trimmed = name.trim();
  if (catalog[trimmed]) {
    return trimmed;
  }
  const lower = trimmed.toLowerCase();
  const aliased = aliases[lower] || aliases[trimmed];
  if (aliased && catalog[aliased]) {
    return aliased;
  }
  const pascal = toPascal(trimmed);
  if (catalog[pascal]) {
    return pascal;
  }
  return "";
}

export function resolveIcon(name?: string, fallback = ""): Component | undefined {
  const resolved = resolveIconName(name) || resolveIconName(fallback);
  return resolved ? catalog[resolved] : undefined;
}

export function registerElementIcons(app: App) {
  for (const [name, component] of Object.entries(catalog)) {
    app.component(name, component);
  }
}

function toPascal(name: string): string {
  return name
    .split(/[-_\s]+/)
    .filter(Boolean)
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
    .join("");
}
