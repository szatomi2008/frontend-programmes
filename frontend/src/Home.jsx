import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'

import { API_URL } from './utils.js'

export default function Home() {
    const [parties, setParties] = useState([])
    const [programmes, setProgrammes] = useState([])
    const [error, setError] = useState('')

    useEffect(() => {
        Promise.all([
            fetch(`${API_URL}/api/parties`).then((response) => response.json()),
            fetch(`${API_URL}/api/programmes`).then((response) => response.json())
        ])
            .then(([partiesData, programmesData]) => {
                setParties(partiesData)
                setProgrammes(programmesData)
            })
            .catch(() => setError('Az adatok betöltése nem sikerült.'))
    }, [])

    return (
        <main className="page home-page">
            <section className="container">
                <h1>Pártok és programjaik</h1>
                <p className="text-muted">Kattints egy pártra az ígéretek megtekintéséhez.</p>
                {error && <p className="empty-state">{error}</p>}
                <div className="card-grid">
                    {parties.map((party) => {
                        const programme = programmes.find((item) => item.party_id === party.id)
                        const content = (
                            <>
                                {party.image ? (
                                    <img className="party-image" src={party.image} alt={party.name} />
                                ) : (
                                    <div className="party-image placeholder" />
                                )}
                                <div className="card-body">
                                    <h2>{party.name}</h2>
                                    <p className="text-muted">
                                        {programme ? programme.title : 'nincs programja'}
                                    </p>
                                </div>
                            </>
                        )

                        return programme ? (
                            <Link key={party.id} to={`/programmes/${programme.id}`} className="card">
                                {content}
                            </Link>
                        ) : (
                            <div key={party.id} className="card">
                                {content}
                            </div>
                        )
                    })}
                </div>
            </section>
        </main>
    )
}
