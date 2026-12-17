import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'

import { API_URL } from './utils.js'

export default function Programmes() {
    const { id } = useParams()
    const [promises, setPromises] = useState([])
    const [message, setMessage] = useState('')

    useEffect(() => {
        fetch(`${API_URL}/api/promises/${id}`)
            .then((response) => response.json())
            .then((data) => {
                setPromises(data)
                setMessage(data.length === 0 ? 'Ehhez a programhoz nem tartozik ígéret.' : '')
            })
            .catch(() => {
                setPromises([])
                setMessage('Az ígéretek betöltése nem sikerült.')
            })
    }, [id])

    return (
        <main className="page">
            <section className="container">
                <h1>Program ígéretei</h1>
                <p className="text-muted">Program azonosító: {id}</p>
                {message && <p className="empty-state">{message}</p>}
                <div className="card-grid two-columns">
                    {promises.map((promise) => (
                        <article key={promise.id} className="card">
                            <div className="card-body">
                                <div className="card-title-row">
                                    <h2>{promise.title}</h2>
                                    <span className="badge">{promise.category}</span>
                                </div>
                                <p className="text-muted">{promise.description}</p>
                            </div>
                        </article>
                    ))}
                </div>
            </section>
        </main>
    )
}
