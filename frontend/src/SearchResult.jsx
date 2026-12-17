import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'

import { API_URL } from './utils.js'

export default function SearchResult() {
    const { searchedWord } = useParams()
    const [results, setResults] = useState([])
    const [message, setMessage] = useState('')

    useEffect(() => {
        if (searchedWord.trim().length < 3) {
            setResults([])
            setMessage('A kereséshez legalább 3 karakter szükséges.')
            return
        }
        fetch(`${API_URL}/api/promises/${encodeURIComponent(searchedWord)}`)
            .then((response) => response.json())
            .then((data) => {
                setResults(data)
                setMessage(data.length === 0 ? `${searchedWord} részletre nincs találat…` : '')
            })
            .catch(() => {
                setResults([])
                setMessage('A keresés nem sikerült.')
            })
    }, [searchedWord])

    return (
        <main className="page">
            <section className="container">
                <h1>Keresési találatok</h1>
                <p className="text-muted">Keresett kifejezés: {searchedWord}</p>
                {message && <p className="warning-state">{message}</p>}
                <div className="card-grid two-columns">
                    {results.map((result) => (
                        <article key={result.promise_id} className="card">
                            <div className="card-body">
                                <div className="result-party">
                                    {result.party_image ? (
                                        <img
                                            className="party-logo"
                                            src={result.party_image}
                                            alt={result.party_name}
                                        />
                                    ) : (
                                        <div className="party-logo placeholder" />
                                    )}
                                    <div>
                                        <p className="party-name">{result.party_name}</p>
                                        <p className="text-muted">{result.party_full_name}</p>
                                    </div>
                                </div>
                                <p>
                                    <strong>Program:</strong> {result.programme_title}
                                </p>
                                <p>
                                    <strong>Ígéret:</strong> {result.promise_title}
                                </p>
                                <p className="text-muted">{result.description}</p>
                                <span className="badge light">{result.category}</span>
                            </div>
                        </article>
                    ))}
                </div>
            </section>
        </main>
    )
}
