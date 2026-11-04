import FormControl from './FormControl.jsx'

export default function Textarea(props) {
  return <FormControl as="textarea" rows={4} {...props} />
}
