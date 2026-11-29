import React from 'react'
import { useState } from 'react'
import Button from './Button'



function LoginPage() {

    const [username, setUserName] = useState('');
    const [password, setPassword] = useState('');

    function loginAction(){
        alert(`The username for this user is ${username} and password is ${password}`)

    }

  return (
    <div>
      <label>UserName</label><input type='text'
      onChange={e=> setUserName(e.target.value)}/><br/>
      <label>Password</label><input type='password'
      onChange={e=> setPassword(e.target.value)}/><br/>
      <Button buttonLabel="Login" action={loginAction}/>
    </div>
  )
}

export default LoginPage
