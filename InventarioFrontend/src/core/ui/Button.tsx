import type { ButtonHTMLAttributes } from "react";

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: "primary" | "secondary" | "ghost" | "danger" | "gold";
  busy?: boolean;
}

const VARIANT_CLASS: Record<NonNullable<ButtonProps["variant"]>, string> = {
  primary: "btn-primary",
  secondary: "btn-outline-secondary",
  ghost: "btn-link text-decoration-none",
  danger: "btn-danger",
  gold: "btn-warning",
};

export function Button({ variant = "primary", busy, className, children, disabled, ...rest }: ButtonProps) {
  return (
    <button
      className={["btn", VARIANT_CLASS[variant], "d-inline-flex align-items-center gap-2", className ?? ""].join(" ").trim()}
      disabled={disabled || busy}
      {...rest}
    >
      {busy ? <span className="spinner-border spinner-border-sm" aria-hidden="true" /> : null}
      <span>{children}</span>
    </button>
  );
}
