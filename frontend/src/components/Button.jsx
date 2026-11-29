export default function Button({ buttonLabel, action }) {
  return (
    <div>
      <button type="button" onClick={action}>{buttonLabel}</button>
    </div>
  )
}
