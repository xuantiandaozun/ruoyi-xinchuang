import { useUserStore } from "@/stores/user";

export function hasPermi(permission: string): boolean {
  const perms = useUserStore().permissions;
  return perms.includes("*:*:*") || perms.includes("*") || perms.includes(permission);
}
