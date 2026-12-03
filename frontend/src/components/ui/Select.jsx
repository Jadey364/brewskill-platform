import FormControl from "./FormControl.jsx";

export default function Select({ options = [], children, ...props }) {
  return (
    <FormControl as="select" {...props}>
      {options.map((option) => (
        <option key={option.value} value={option.value}>
          {option.label}
        </option>
      ))}
      {children}
    </FormControl>
  );
}