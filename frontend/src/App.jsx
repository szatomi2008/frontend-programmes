import { Route, Routes } from 'react-router-dom'

import './App.css'
import Home from './Home.jsx'
import MyMenu from './MyMenu.jsx'
import Programmes from './Programmes.jsx'
import SearchResult from './SearchResult.jsx'

export default function App() {
    return (
        <div className="app-shell">
            <MyMenu />
            <Routes>
                <Route path="/" element={<Home />} />
                <Route path="/programmes/:id" element={<Programmes />} />
                <Route path="/search/:searchedWord" element={<SearchResult />} />
            </Routes>
        </div>
    )
}
