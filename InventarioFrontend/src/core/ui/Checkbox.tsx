import type { InputHTMLAttributes, ReactNode } from "react";

interface CheckboxProps extends InputHTMLAttributes<HTMLInputElement> {
  label: ReactNode;
  description?: ReactNode;
}

export function Checkbox({ label, description, className, id, ...rest }: CheckboxProps) {
  const checkboxId = id ?? `chk-${Math.random().toString(36).slice(2, 9)}`;
  return (
    <div className={["form-check", className ?? ""].join(" ").trim()}>
      <input type="checkbox" className="form-check-input" id={checkboxId} {...rest} />
      <label className="form-check-label" htmlFor={checkboxId}>
        <span className="d-block">{label}</span>
        {description ? <span className="d-block small text-secondary">{description}</span> : null}
      </label>
    </div>
  );
}
