import { useState } from 'react'
import { FaHome, FaSearch } from 'react-icons/fa'
import { Link, useNavigate } from 'react-router-dom'

export default function MyMenu() {
    const [searchedWord, setSearchedWord] = useState('')
    const navigate = useNavigate()

    function handleSubmit(event) {
        event.preventDefault()
        const word = searchedWord.trim()
        if (word.length < 3) {
            return
        }
        navigate(`/search/${encodeURIComponent(word)}`)
    }

    return (
        <nav className="menu">
            <Link to="/" className="menu-home">
                <FaHome />
                <span>Home</span>
            </Link>
            <form className="form" onSubmit={handleSubmit}>
                <input
                    type="text"
                    value={searchedWord}
                    onChange={(event) => setSearchedWord(event.target.value)}
                    placeholder="Keresés (min. 3 karakter)"
                />
                <button type="submit" className="button">
                    <FaSearch />
                    <span>Keres</span>
                </button>
            </form>
        </nav>
    )
}
