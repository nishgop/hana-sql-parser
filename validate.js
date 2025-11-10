#!/usr/bin/env node
/**
 * Simple CLI tool for validating HANA SQL queries
 * Usage: node validate.js "SELECT * FROM users"
 */

const http = require('http');
const url = require('url');

const SERVICE_URL = process.env.HANA_VALIDATOR_URL || 'http://localhost:8080';

function validateSQL(sql) {
    return new Promise((resolve, reject) => {
        const encodedSQL = encodeURIComponent(sql);
        const requestUrl = `${SERVICE_URL}/validate?sql=${encodedSQL}`;
        
        const parsedUrl = url.parse(requestUrl);
        
        const options = {
            hostname: parsedUrl.hostname,
            port: parsedUrl.port,
            path: parsedUrl.path,
            method: 'GET',
            timeout: 5000
        };
        
        const req = http.request(options, (res) => {
            let data = '';
            
            res.on('data', (chunk) => {
                data += chunk;
            });
            
            res.on('end', () => {
                try {
                    const result = JSON.parse(data);
                    resolve(result);
                } catch (e) {
                    reject(new Error('Invalid JSON response'));
                }
            });
        });
        
        req.on('error', (e) => {
            reject(e);
        });
        
        req.on('timeout', () => {
            req.destroy();
            reject(new Error('Request timeout'));
        });
        
        req.end();
    });
}

// Main
const args = process.argv.slice(2);

if (args.length === 0) {
    console.log('Usage: node validate.js "SQL QUERY"');
    console.log('\nExamples:');
    console.log('  node validate.js "SELECT * FROM users"');
    console.log('  node validate.js "SELECT id, name FROM employees WHERE salary > 50000"');
    process.exit(1);
}

const sql = args.join(' ');

validateSQL(sql)
    .then(result => {
        if (result.valid) {
            console.log('✅ VALID');
            process.exit(0);
        } else {
            console.log('❌ INVALID');
            if (result.error) {
                console.log(`Error: ${result.error}`);
            }
            process.exit(1);
        }
    })
    .catch(error => {
        console.error(`❌ Error: ${error.message}`);
        process.exit(1);
    });

