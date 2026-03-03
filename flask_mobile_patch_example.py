"""
Patch example for smallapp/app.py
Add these routes without breaking existing web/session logic.
"""

from flask import request, jsonify, session


@app.post('/api/mobile/login')
def api_mobile_login():
    data = request.get_json(silent=True) or {}
    username = (data.get('username') or '').strip()
    password = data.get('password') or ''

    # Reuse your existing auth function here.
    user = authenticate_user(username, password)
    if not user:
        return jsonify({'ok': False, 'error': 'Invalid username or password'}), 401

    session['uid'] = user.id
    return jsonify({'ok': True, 'user': {'id': user.id, 'username': user.username}})


@app.post('/api/mobile/logout')
def api_mobile_logout():
    session.clear()
    return jsonify({'ok': True})


@app.get('/api/mobile/pantry')
def api_mobile_pantry():
    uid = session.get('uid')
    if not uid:
        return jsonify({'ok': False, 'error': 'Unauthorized'}), 401

    # Reuse your existing pantry query logic here.
    rows = list_user_pantry(uid)

    items = []
    for r in rows:
        items.append({
            'id': r.id,
            'name': r.name,
            'quantity': float(r.quantity) if r.quantity is not None else None,
            'unit': r.unit,
            'expiry_date': r.expiry_date.isoformat() if r.expiry_date else None,
        })

    return jsonify({'ok': True, 'items': items})
