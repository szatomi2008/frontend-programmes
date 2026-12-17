import cors from 'cors'
import 'dotenv/config'
import express from 'express'
import mysql from 'mysql2'

const app = express()
const PORT = process?.env?.PORT || 3000

const conn = mysql.createConnection({
    host: process.env.DB_HOST,
    port: process.env.DB_PORT,
    user: process.env.DB_USER,
    password: process.env.DB_PASSWORD,
    database: process.env.DB_NAME,
    charset: 'utf8mb4'
})

const db = conn.promise()

app.use(cors())
app.use(express.json())

app.get('/api/parties', async (req, res) => {
    try {
        const [rows] = await db.query('SELECT id, name, full_name, founded_year, description, image FROM parties ORDER BY name')
        res.json(rows)
    } catch (error) {
        res.status(500).json({ error: error.message })
    }
})

app.get('/api/programmes', async (req, res) => {
    try {
        const [rows] = await db.query('SELECT id, party_id, title, description, year FROM programmes ORDER BY title')
        res.json(rows)
    } catch (error) {
        res.status(500).json({ error: error.message })
    }
})

app.get('/api/programmes/:party_id', async (req, res) => {
    try {
        const [rows] = await db.query(
            'SELECT id, party_id, title, description, year FROM programmes WHERE party_id = ?',
            [req.params.party_id]
        )
        res.json(rows)
    } catch (error) {
        res.status(500).json({ error: error.message })
    }
})

async function getPromisesOfProgramme(programmeId) {
    const [rows] = await db.query(
        'SELECT id, programme_id, title, description, category FROM promises WHERE programme_id = ? ORDER BY id',
        [programmeId]
    )
    return rows
}

async function searchPromises(word) {
    const like = `%${word}%`
    const [rows] = await db.query(
        `SELECT pa.id AS party_id, pa.name AS party_name, pa.full_name AS party_full_name, pa.image AS party_image,
            pr.id AS programme_id, pr.title AS programme_title, pr.year,
            po.id AS promise_id, po.title AS promise_title, po.description, po.category
        FROM promises po
        JOIN programmes pr ON pr.id = po.programme_id
        JOIN parties pa ON pa.id = pr.party_id
        WHERE pa.full_name LIKE ? OR pr.title LIKE ? OR po.description LIKE ?
        ORDER BY pr.id, po.id`,
        [like, like, like]
    )
    return rows
}

app.get('/api/promises/:value', async (req, res) => {
    try {
        const value = req.params.value
        if (/^\d+$/.test(value)) {
            res.json(await getPromisesOfProgramme(value))
        } else {
            res.json(await searchPromises(value))
        }
    } catch (error) {
        res.status(500).json({ error: error.message })
    }
})

app.patch('/api/update-promise', async (req, res) => {
    try {
        const { id, programme_id } = req.body
        if (!id || !programme_id) {
            return res.status(400).json({ error: 'Az ígéret és a program azonosítója kötelező.' })
        }
        const [result] = await db.query('UPDATE promises SET programme_id = ? WHERE id = ?', [programme_id, id])
        if (result.affectedRows === 0) {
            return res.status(404).json({ error: 'Nincs ilyen ígéret.' })
        }
        res.json({ message: 'Sikeresen módosítva.', affectedRows: result.affectedRows })
    } catch (error) {
        res.status(500).json({ error: error.message })
    }
})

app.post('/api/parties', async (req, res) => {
    try {
        const { name, full_name, founded_year, description, image } = req.body
        if (!name || !full_name || !founded_year) {
            return res.status(400).json({ error: 'A név, a teljes név és az alapítás éve kötelező.' })
        }
        const [result] = await db.query(
            'INSERT INTO parties (name, full_name, founded_year, description, image) VALUES (?, ?, ?, ?, ?)',
            [name, full_name, founded_year, description ?? null, image ?? null]
        )
        res.status(201).json({ message: 'Párt sikeresen felvéve.', id: result.insertId })
    } catch (error) {
        res.status(500).json({ error: error.message })
    }
})

app.delete('/api/parties', async (req, res) => {
    try {
        const { id } = req.body
        if (!id) {
            return res.status(400).json({ error: 'A párt azonosítója kötelező.' })
        }
        const [result] = await db.query('DELETE FROM parties WHERE id = ?', [id])
        if (result.affectedRows === 0) {
            return res.status(404).json({ error: 'Nincs ilyen párt.' })
        }
        res.json({ message: 'Párt sikeresen törölve.', affectedRows: result.affectedRows })
    } catch (error) {
        res.status(500).json({ error: error.message })
    }
})

app.listen(PORT, () => {
    console.log(`Backend listening on http://localhost:${PORT}`)
})
