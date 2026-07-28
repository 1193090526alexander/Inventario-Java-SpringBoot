import type { InputHTMLAttributes, ReactNode, SelectHTMLAttributes } from "react";

interface FieldShellProps {
  label: string;
  hint?: string;
  error?: string;
  required?: boolean;
  children: ReactNode;
}

function FieldShell({ label, hint, error, required, children }: FieldShellProps) {
  return (
    <label className="d-block mb-0 w-100">
      <span className="form-label small fw-semibold text-secondary-emphasis mb-1 d-block">
        {label}
        {required ? <span className="text-danger"> *</span> : null}
      </span>
      {children}
      {error ? (
        <span className="form-text text-danger d-block">{error}</span>
      ) : hint ? (
        <span className="form-text d-block">{hint}</span>
      ) : null}
    </label>
  );
}

interface TextFieldProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string;
  hint?: string;
  error?: string;
}

export function TextField({ label, hint, error, required, className, ...rest }: TextFieldProps) {
  return (
    <FieldShell label={label} hint={hint} error={error} required={required}>
      <input className={["form-control", error ? "is-invalid" : "", className ?? ""].join(" ").trim()} {...rest} />
    </FieldShell>
  );
}

interface SelectFieldProps extends SelectHTMLAttributes<HTMLSelectElement> {
  label: string;
  hint?: string;
  error?: string;
}

export function SelectField({ label, hint, error, required, className, children, ...rest }: SelectFieldProps) {
  return (
    <FieldShell label={label} hint={hint} error={error} required={required}>
      <select className={["form-select", error ? "is-invalid" : "", className ?? ""].join(" ").trim()} {...rest}>
        {children}
      </select>
    </FieldShell>
  );
}
