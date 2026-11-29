import { useEffect, useState } from 'react'

import axios from 'axios'

const api = '/api/offices'
const emptyOffice = { name: '', officeNumber: '' }

async function request(path, options) {
  const response = await fetch(api + path, options)
  if (!response.ok) {
    const message = await response.text()
    throw new Error(message && !message.startsWith('{') ? message : 'Request failed (HTTP ' + response.status + ').')
  }
  return response
}

export default function Office() {
  const [offices, setOffices] = useState([])
  const [search, setSearch] = useState('')
  const [draft, setDraft] = useState(emptyOffice)
  const [message, setMessage] = useState('')
  const [listError, setListError] = useState('')
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [numberToDelete, setNumberToDelete] = useState('')

  function refreshOffices() {
    return request('/all')
      .then(response => response.json())
      .then(data => {
        setOffices(data)
        setListError('')
      })
      .catch(() => {
        setListError('Could not load offices. Check that the clinic API is running.')
      })
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    void refreshOffices()
  }, [])

  async function addOffice(name) {
    setBusy(true)
    setMessage('')
    try {
      const { data } = await axios.post(api + '/save', {
        name,
        officeNumber: Number(draft.officeNumber),
      })
      if (data !== 'saved successfully') {
        setMessage(typeof data === 'string' ? data : 'Could not add the office.')
        return
      }
      setDraft(emptyOffice)
      setMessage('Office added.')
      await refreshOffices()
    } catch (error) {
      setMessage(error.message)
    } finally {
      setBusy(false)
    }
  }

  function saveOffice(event) {
    event.preventDefault()
    const name = draft.name.trim()
    if (!name) {
      setMessage('Enter an office name.')
      return
    }

    void addOffice(name)
  }

  async function deleteOfficeRow(office) {
    const label = office.officeNumber ?? office.name ?? 'this record'
    if (!window.confirm('Delete office ' + label + '?')) return

    setBusy(true)
    setMessage('')
    try {
      const response = await axios.delete(api + '/' + office.id)
      // Older versions of the API return this message with HTTP 200.
      if (response.data === 'Office not found') {
        setMessage('This office has already been removed.')
      } else {
        setMessage('Office deleted.')
      }
      setOffices(currentOffices => currentOffices.filter(row => row.id !== office.id))
    } catch (error) {
      if (error.response?.status === 409) {
        setMessage('Unassign the office from its doctor before deleting it.')
      } else {
        setMessage('Could not delete the office. Try again.')
      }
    } finally {
      setBusy(false)
    }
  }

  async function deleteOfficeByNumber(event) {
    event.preventDefault()
    if (!window.confirm('Delete office ' + numberToDelete + '?')) return

    setBusy(true)
    setMessage('')
    try {
      await axios.delete(`${api}/number/${Number(numberToDelete)}`)
      setMessage('Office deleted.')
      setNumberToDelete('')
      await refreshOffices()
    } catch (error) {
      const status = error.response?.status
      if (status === 404) {
        setMessage('Office number not found.')
      } else if (status === 409) {
        setMessage('Unassign the office from its doctor before deleting it.')
      } else {
        setMessage('Could not delete the office. Try again.')
      }
    } finally {
      setBusy(false)
    }
  }

  const query = search.trim().toLowerCase()
  const matchingOffices = offices.filter(office => {
    const name = (office.name ?? '').toLowerCase()
    const number = String(office.officeNumber ?? '')
    return name.includes(query) || number.includes(query)
  })

  return (
    <section>
      <h1>Offices</h1>
      <form onSubmit={saveOffice}>
        <fieldset disabled={busy}>
          <legend>Add office</legend>
          <label htmlFor="officeNumber">Office number</label>{' '}
          <input id="officeNumber" type="number" step="1" min="-2147483648" max="2147483647" required
            value={draft.officeNumber ?? ''} onChange={event => setDraft({ ...draft, officeNumber: event.target.value })} />
          <br />
          <label htmlFor="officeName">Office name</label>{' '}
          <input id="officeName" required value={draft.name ?? ''}
            onChange={event => setDraft({ ...draft, name: event.target.value })} />
          <br />
          <button type="submit" disabled={loading}>Add office</button>
        </fieldset>
      </form>
      <form onSubmit={deleteOfficeByNumber}>
        <label htmlFor="deleteOfficeNumber">Office number to delete</label>{' '}
        <input id="deleteOfficeNumber" type="number" step="1" min="-2147483648" max="2147483647"
          required disabled={busy} value={numberToDelete}
          onChange={event => setNumberToDelete(event.target.value)} />
        <button type="submit" disabled={busy || loading}>Delete by number</button>
      </form>
      <p role="status">{message}</p>
      <label htmlFor="officeSearch">Search by office name or number</label>{' '}
      <input id="officeSearch" type="search" value={search}
        onChange={event => setSearch(event.target.value)} />{' '}
      <button type="button" disabled={busy || loading} onClick={() => {
        setLoading(true)
        void refreshOffices()
      }}>Refresh offices</button>
      {listError && <p role="alert">{listError}</p>}
      <table className="office-table" aria-busy={loading}>
        <thead>
          <tr>
            <th scope="col">Office number</th>
            <th scope="col">Office name</th>
            <th scope="col">Action</th>
          </tr>
        </thead>
        <tbody>
          {matchingOffices.map(office => (
            <tr key={office.id}>
              <td>{office.officeNumber}</td>
              <td>{office.name}</td>
              <td>
                <button type="button" disabled={busy || loading} onClick={() => deleteOfficeRow(office)}>Delete</button>{' '}
                <button type="button" disabled>Update</button>
              </td>
            </tr>
          ))}
          {matchingOffices.length === 0 && (
            <tr>
              <td colSpan={3}>
                {loading ? 'Loading offices…' : listError ? 'Office list unavailable.' :
                  query ? 'No offices match your search.' : 'No offices available.'}
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </section>
  )
}
